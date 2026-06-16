# Example Requirement

I want to build a marketplace platform where clients can post job requests and experts can apply with proposals.

## Actors
- Client
- Expert
- Admin

## Features
- Client can create, edit, publish, and close job posts.
- Expert can search/filter jobs by skill, category, budget, and timeline.
- Expert can submit one proposal per job.
- Proposal includes cover letter, proposed budget, proposed timeline, and milestones.
- Client can review proposals, view expert profiles, shortlist experts, and accept one proposal.
- When a proposal is accepted, the job becomes in progress.
- Admin can moderate users, job posts, and proposals.

## Business Rules
- Expert can apply only to OPEN jobs.
- Each expert can submit only one proposal per job.
- Proposal starts as SUBMITTED.
- Proposal can become SHORTLISTED, ACCEPTED, REJECTED, or WITHDRAWN.
- When proposal is ACCEPTED, JobPost status becomes IN_PROGRESS.
- Budget and milestone amount cannot be negative.

## Entities
- User
- ClientProfile
- ExpertProfile
- JobPost
- Proposal
- ProposalMilestone
- Notification

## Non-functional Requirements
- Role-based access control.
- Audit critical status changes.
- Support future payment/milestone features.
