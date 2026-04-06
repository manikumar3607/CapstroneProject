export enum Role {
    ADMIN = 'ADMIN',
    CUSTOMER = 'CUSTOMER',
    UNDERWRITER = 'UNDERWRITER',
    CLAIMS_OFFICER = 'CLAIMS_OFFICER'
}

export enum PolicyStatus {
    PENDING_ASSIGNMENT = 'PENDING_ASSIGNMENT',
    UNDER_REVIEW = 'UNDER_REVIEW',
    APPROVED = 'APPROVED',
    ACTIVE = 'ACTIVE',
    REJECTED = 'REJECTED',
    EXPIRED = 'EXPIRED'
}

export enum ClaimStatus {
    PENDING_ASSIGNMENT = 'PENDING_ASSIGNMENT',
    UNDER_REVIEW = 'UNDER_REVIEW',
    APPROVED = 'APPROVED',
    REJECTED = 'REJECTED'
}

export interface User {
    id?: number;
    username: string;
    role: Role;
}

export interface Customer {
    id?: number;
    companyName: string;
    contactEmail: string;
    user?: User;
}

export interface AerospaceAsset {
    id?: number;
    model: string;
    manufacturer: string;
    serialNumber: string;
    manufacturingYear: number;
    estimatedValue: number;
    customer?: Customer;
}

export interface PolicyProduct {
    id?: number;
    name: string;
    baseRate: number;
    description: string;
    active?: boolean;
    durationInMonths?: number;
    maxCoverageAmount?: number;
    aggregateLimit?: number;
    deductibleAmount?: number;
    minClaimIntervalDays?: number;
}

export interface Policy {
    id?: number;
    // Flat asset fields (from PolicyDTO)
    assetId?: number;
    assetModel?: string;
    assetManufacturer?: string;
    assetSerialNumber?: string;
    assetManufacturingYear?: number;
    assetEstimatedValue?: number;
    // Flat product fields
    productId?: number;
    productName?: string;
    productBaseRate?: number;
    maxCoverageAmount?: number;
    aggregateLimit?: number;
    deductibleAmount?: number;
    durationInMonths?: number;
    // Policy fields
    riskScore: number;
    premium: number;
    status: PolicyStatus;
    isPaid: boolean;
    paymentFrequency?: 'MONTHLY' | 'ANNUAL';
    totalPaidOut?: number;
    totalPaidPremiums?: number;
    startDate?: string;
    expiryDate?: string;
    lastRenewalDate?: string;
    // Relations (flat)
    assignedUnderwriterId?: number;
    assignedUnderwriterUsername?: string;
    approvedByUsername?: string;
    customerId?: number;
    customerCompanyName?: string;
    // Legacy nested (kept for backward compat if any template uses them)
    policyProduct?: PolicyProduct;
    aerospaceAsset?: AerospaceAsset;
    assignedUnderwriter?: User;
}


export interface Claim {
    id?: number;
    policy?: Policy;
    claimAmount: number;
    approvedPayoutAmount?: number;
    status: ClaimStatus;
    assignedClaimsOfficer?: User;
    reviewedBy?: User;
    submissionDate?: string;
    incidentDescription?: string;
    documentPath?: string;
    documentOriginalName?: string;
    aiVerdict?: string;
}

export interface Notification {
    id?: number;
    message: string;
    type: string;
    isRead: boolean;
    createdAt: string;
}

export interface Reinsurance {
    id?: number;
    policy?: Policy;
    reinsurerName: string;
    sharePercentage: number;
}

export interface ReinsuranceRequest {
    policyId: number;
    reinsurerName: string;
    sharePercentage: number;
}
