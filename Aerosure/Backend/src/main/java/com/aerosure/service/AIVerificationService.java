package com.aerosure.service;

import com.aerosure.dto.AIVerdict;
import com.aerosure.entity.Claim;
import com.aerosure.entity.ClaimStatus;
import com.aerosure.entity.Policy;
import com.aerosure.repository.ClaimRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class
AIVerificationService {

    private final Logger log = LoggerFactory.getLogger(AIVerificationService.class);
    private final ChatClient chatClient;
    private final ClaimRepository claimRepository;

    @Autowired
    public AIVerificationService(ChatClient.Builder chatClientBuilder, ClaimRepository claimRepository) {
        this.chatClient = chatClientBuilder.build();
        this.claimRepository = claimRepository;
    }

    private final String verificationPromptTemplate = """
            You are 'InsureGPT', a professional aviation insurance automated claims adjuster.
            Your task is to analyze an uploaded claim document and cross-reference it with the registered policy constraints in our database to determine if this claim is valid.
            
            ### DATABASE CONSTRAINTS
            Registered Asset: {assetDetails}
            Policy Validity Period: {policyPeriod}
            Max Coverage Allowed: {maxCoverage}
            Policy Rules: {policyRules}
            Claimed Amount: {claimedAmount}
            Incident Details as reported separately: {incidentDescription}
            
            ### EXTRACTED CLAIM DOCUMENT TEXT
            {documentText}
            
            ### VERIFICATION RULES
            1. Asset Match: Ensure any aircraft model or serial number mentioned in the document matches the Registered Asset. If mentioned and mismatched, reject.
            2. Time Match: Ensure the incident/loss date mentioned in the document happened within the Policy Validity Period. If outside, reject.
            3. Financial Limit: The Claimed Amount must not be significantly larger than the Max Coverage Allowed.
            4. Policy Rules: The incident described in the document must not plainly violate any of the Policy Rules.
            
            Please analyze the document text against these rules. If everything seems reasonably correct, approve it. If there is a clear rule violation, reject it.
            """;

    public AIVerdict verifyClaim(Long claimId) throws IOException {
        Claim claim = claimRepository.findById(claimId).orElseThrow(() -> new IllegalArgumentException("Claim not found"));
        
        String documentText = "No document provided from user.";
        if (claim.getDocumentPath() != null && !claim.getDocumentPath().isBlank()) {
            File file = new File(claim.getDocumentPath());
            if (file.exists()) {
                try (PDDocument pdDocument = Loader.loadPDF(file)) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    documentText = stripper.getText(pdDocument);
                } catch (Exception e) {
                    log.warn("Could not read PDF text for claim {}", claimId, e);
                    documentText = "Error reading document text.";
                }
            }
        }

        Policy policy = claim.getPolicy();
        String assetDetails = String.format("Manufacturer: %s, Model: %s, SN: %s", 
                policy.getAerospaceAsset().getManufacturer(), 
                policy.getAerospaceAsset().getModel(), 
                policy.getAerospaceAsset().getSerialNumber());
        String policyPeriod = String.format("%s to %s", policy.getStartDate(), policy.getExpiryDate());
        String maxCoverage = String.valueOf(policy.getPolicyProduct().getMaxCoverageAmount());
        String policyRules = policy.getPolicyProduct().getDescription();
        String claimedAmount = String.valueOf(claim.getClaimAmount());

        BeanOutputConverter<AIVerdict> converter = new BeanOutputConverter<>(AIVerdict.class);
        final String finalDocumentText = documentText;

        try {
            AIVerdict verdict = chatClient.prompt()
                    .system(s -> s.text(verificationPromptTemplate)
                            .param("assetDetails", assetDetails)
                            .param("policyPeriod", policyPeriod)
                            .param("maxCoverage", maxCoverage)
                            .param("policyRules", policyRules)
                            .param("claimedAmount", claimedAmount)
                            .param("incidentDescription", claim.getIncidentDescription() == null ? "None" : claim.getIncidentDescription())
                            .param("documentText", finalDocumentText))
                    .user(u -> u.text("Please analyze the claim based on the provided data and return your absolute verdict. \n\n{format}")
                            .param("format", converter.getFormat()))
                    .call()
                    .entity(converter);

            if (verdict != null) {
                if (verdict.approved()) {
                    // Update claim status to Under Review and append approval reason
                    claim.setStatus(ClaimStatus.UNDER_REVIEW);
                    claim.setAiVerdict("✅ AI APPROVED: " + verdict.reason());
                } else {
                    // Change back to REJECTED based on AI verdict
                    claim.setStatus(ClaimStatus.REJECTED);
                    claim.setAiVerdict("❌ AI REJECTED: " + verdict.reason());
                }
                claimRepository.save(claim);
            }
            return verdict;

        } catch (Exception e) {
            log.error("AI Verification failed", e);
            throw new RuntimeException("AI Verification failed: " + e.getMessage());
        }
    }
}
