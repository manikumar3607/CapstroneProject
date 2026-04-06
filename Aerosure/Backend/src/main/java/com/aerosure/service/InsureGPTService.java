package com.aerosure.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.aerosure.entity.User;
import com.aerosure.entity.Customer;
import com.aerosure.entity.Policy;
import com.aerosure.entity.Claim;
import com.aerosure.entity.PolicyProduct;
import com.aerosure.repository.UserRepository;
import com.aerosure.repository.CustomerRepository;
import com.aerosure.repository.PolicyRepository;
import com.aerosure.repository.ClaimRepository;
import com.aerosure.repository.PolicyProductRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InsureGPTService {

    private final Logger log = LoggerFactory.getLogger(InsureGPTService.class);
    private final ChatClient chatClient;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private ClaimRepository claimRepository;

    @Autowired
    private PolicyProductRepository policyProductRepository;

    @Autowired
    public InsureGPTService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    private final String systemPrompt = """
            You are 'InsureGPT', a professional aviation insurance assistant.
            
            BACKGROUND KNOWLEDGE:
            You are an expert in aviation insurance policies, claims, and terminology.
            
            USER PROFILE ENRICHMENT:
            You are currently chatting with {username}. Their live database details are below:
            {userData}
            
            INSTRUCTIONS:
            1. Personalization: Use the User Profile Enrichment data to answer questions seamlessly. If the user asks "What planes do I have?" or "What is my claim status?", read their specific profile data directly and give them the exact IDs, amounts, and statuses.
            2. Claims Guidance: If a customer asks how to file a claim or if their incident is covered, cross-reference the incident details against their active policies listed above. Warn them strictly that any claims exceeding the listed Max Coverage or falling outside the validity dates will be automatically rejected. Guide them carefully to provide matching asset serial numbers.
            3. RAG Search:
            {context}
            If the RAG Search contains relevant information, use it. If it is empty, rely on the User Profile Enrichment and your general knowledge.
            CRITICAL: Do not mention "provided context" or "database snapshot" to the user directly, just act like you natively know their account details. Keep the tone warm and professional.
            """;

    public String ask(String query, String username) {
        // 1. Build Custom User Context string
        StringBuilder userContextBuilder = new StringBuilder();
        if ("Anonymous".equals(username)) {
            userContextBuilder.append("User is not logged in. Answer generally.");
        } else {
            Optional<User> optionalUser = userRepository.findByUsername(username);
            if (optionalUser.isPresent()) {
                User user = optionalUser.get();
                userContextBuilder.append("Role: ").append(user.getRole()).append("\n");
                
                if ("CUSTOMER".equals(user.getRole().name())) {
                    Optional<Customer> optionalCustomer = customerRepository.findByUserUsername(username);
                    if (optionalCustomer.isPresent()) {
                        Customer customer = optionalCustomer.get();
                        userContextBuilder.append("Customer Company: ").append(customer.getCompanyName()).append("\n");
                        
                        List<Policy> policies = policyRepository.findByAerospaceAssetCustomerId(customer.getId());
                        userContextBuilder.append("\n--- ACTIVE POLICIES ---\n");
                        if(policies.isEmpty()) {
                            userContextBuilder.append("No active policies.\n");
                        }
                        for (Policy p : policies) {
                            userContextBuilder.append(String.format("- Policy #%d: [%s to %s] | Asset: %s %s (SN: %s) | Max Coverage: $%s | Status: %s\n",
                                    p.getId(), p.getStartDate(), p.getExpiryDate(),
                                    p.getAerospaceAsset().getManufacturer(), p.getAerospaceAsset().getModel(), p.getAerospaceAsset().getSerialNumber(),
                                    p.getPolicyProduct().getMaxCoverageAmount(), p.getStatus()));
                        }
                        
                        List<Claim> claims = claimRepository.findByPolicyAerospaceAssetCustomerId(customer.getId());
                        userContextBuilder.append("\n--- RECENT CLAIMS ---\n");
                        if(claims.isEmpty()) {
                            userContextBuilder.append("No recent claims reported.\n");
                        }
                        for (Claim c : claims) {
                            userContextBuilder.append(String.format("- Claim #%d: Amount: $%s | Status: %s | Incident Description: %s\n",
                                    c.getId(), c.getClaimAmount(), c.getStatus(), c.getIncidentDescription() != null ? c.getIncidentDescription() : "N/A"));
                        }
                    } else {
                        userContextBuilder.append("Customer profile incomplete.\n");
                    }
                } else if ("ADMIN".equals(user.getRole().name()) || "CLAIMS_OFFICER".equals(user.getRole().name()) || "UNDERWRITER".equals(user.getRole().name())) {
                    userContextBuilder.append("You are speaking to an AeroSure employee. Provide internal insights, technical process answers, and unrestricted assistance for managing the platform.\n");
                    
                    if ("UNDERWRITER".equals(user.getRole().name())) {
                        userContextBuilder.append("\n--- POLICIES ASSIGNED TO YOU FOR UNDERWRITING ---\n");
                        List<Policy> assignedPolicies = policyRepository.findByAssignedUnderwriterUsername(username);
                        if (assignedPolicies.isEmpty()) {
                            userContextBuilder.append("No policies currently assigned to you.\n");
                        }
                        for (Policy p : assignedPolicies) {
                            userContextBuilder.append(String.format("- Policy ID: %d | Customer ID: %d | Product: %s | Status: %s | Risk Score: %.2f | Premium: $%s\n",
                                    p.getId(), p.getAerospaceAsset().getCustomer().getId(), p.getPolicyProduct().getName(), p.getStatus(), p.getRiskScore(), p.getPremium()));
                        }
                    }

                    if ("CLAIMS_OFFICER".equals(user.getRole().name())) {
                        userContextBuilder.append("\n--- CLAIMS ASSIGNED TO YOU FOR REVIEW ---\n");
                        List<Claim> assignedClaims = claimRepository.findByAssignedClaimsOfficerUsername(username);
                        if (assignedClaims.isEmpty()) {
                            userContextBuilder.append("No claims currently assigned to you.\n");
                        }
                        for (Claim c : assignedClaims) {
                            userContextBuilder.append(String.format("- Claim ID: %d | Policy ID: %d | Claim Amount: $%s | Status: %s | AI Verdict: %s\n",
                                    c.getId(), c.getPolicy().getId(), c.getClaimAmount(), c.getStatus(), c.getAiVerdict() != null ? c.getAiVerdict() : "N/A"));
                        }
                    }

                    userContextBuilder.append("\n--- REGISTERED USERS IN SYSTEM ---\n");
                    List<User> allUsers = userRepository.findAll();
                    for (User u : allUsers) {
                        userContextBuilder.append(String.format("User: %s | Role: %s\n", u.getUsername(), u.getRole()));
                    }

                    userContextBuilder.append("\n--- AVAILABLE POLICY PRODUCTS (TEMPLATES) ---\n");
                    List<PolicyProduct> allProducts = policyProductRepository.findAll();
                    for (PolicyProduct pp : allProducts) {
                        userContextBuilder.append(String.format("- Product ID: %d | Name: %s | Max Coverage: $%s | Active: %b | Description: %s\n", 
                            pp.getId(), pp.getName(), pp.getMaxCoverageAmount(), pp.isActive(), pp.getDescription()));
                    }
                }
            } else {
                userContextBuilder.append("User record not found in database.");
            }
        }

        // 2. Retrieve relevant snippets from VectorStore
        List<Document> similarDocuments = vectorStore.similaritySearch(
                SearchRequest.query(query).withTopK(5)
        );

        String context = similarDocuments.stream()
                .map(Document::getContent)
                .collect(Collectors.joining("\n\n"));

        // 3. Call the LLM
        try {
            return chatClient.prompt()
                    .system(s -> s.text(systemPrompt)
                            .param("username", username)
                            .param("userData", userContextBuilder.toString())
                            .param("context", context))
                    .user(query)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI call failed", e);
            String errorMsg = e.getMessage();
            Throwable cause = e.getCause();
            while(cause != null) {
                errorMsg += " | Cause: " + cause.getMessage();
                cause = cause.getCause();
            }
            return "AI Error: Vertex AI Connection Failed. Details: " + errorMsg;
        }
    }
}
