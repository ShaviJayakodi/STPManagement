\# Software Requirements Document

\## Photography \& Wedding Car Hire Management System



\*\*Project Name:\*\* Photography \& Wedding Car Hire Management System  

\*\*Document Type:\*\* Software Requirements Document  

\*\*Version:\*\* 1.1  

\*\*Date:\*\* September 9, 2025  

\*\*Status:\*\* Draft  

\*\*Prepared By:\*\* \[Your Name]  

\*\*Reviewed By:\*\* \[Reviewer Name]  

\*\*Approved By:\*\* \[Approver Name]



---



\## Table of Contents



1\. \[Introduction](#1-introduction)

2\. \[System Overview](#2-system-overview)

3\. \[Functional Requirements](#3-functional-requirements)

4\. \[Non-Functional Requirements](#4-non-functional-requirements)

5\. \[System Architecture](#5-system-architecture)

6\. \[User Interface Requirements](#6-user-interface-requirements)

7\. \[Data Requirements](#7-data-requirements)

8\. \[Integration Requirements](#8-integration-requirements)

9\. \[Security Requirements](#9-security-requirements)

10\. \[Performance Requirements](#10-performance-requirements)

11\. \[Assumptions and Constraints](#11-assumptions-and-constraints)

12\. \[Glossary](#12-glossary)



---



\## 1. Introduction



\### 1.1 Purpose

This Software Requirements Document (SRD) defines the functional and non-functional requirements for the Photography \& Wedding Car Hire Management System. The system is designed to streamline business operations for a dual-service company offering photography services and wedding car hire services.



\### 1.2 Scope

The system will encompass:

\- Customer relationship management

\- Event booking and management

\- Package and pricing management

\- Payment processing and tracking

\- Staff management

\- Expense tracking

\- Automated notifications

\- Reporting and analytics

\- Document generation (quotations, receipts, reports)



\### 1.3 Intended Audience

\- Business owners and managers

\- Administrative staff

\- Development team

\- Quality assurance team

\- System administrators



\### 1.4 Document Conventions

\- \*\*Bold text:\*\* Key terms and important information

\- \*Italicized text:\* System responses and UI elements

\- `Code format:` Technical specifications and data fields



---



\## 2. System Overview



\### 2.1 Business Context

The system supports a business operating in two primary domains:

1\. \*\*Photography Services\*\* - Wedding photography, homecoming events, and general event photography

2\. \*\*Wedding Car Hire Services\*\* - Vehicle rental for wedding ceremonies



\### 2.2 System Goals

\- Centralize customer and event management

\- Automate payment tracking and notifications

\- Streamline quotation and receipt generation

\- Provide comprehensive reporting capabilities

\- Optimize staff and resource allocation

\- Track business expenses effectively



\### 2.3 Key Benefits

\- Reduced administrative overhead

\- Improved customer communication

\- Enhanced payment collection efficiency

\- Better business insights through reporting

\- Standardized pricing and package management



---



\## 3. Functional Requirements



\### 3.1 Category and Package Management



\#### 3.1.1 Service Category Structure



\*\*Primary Categories:\*\*

1\. Photography Services

2\. Wedding Car Hire Services



\*\*Photography Sub-Categories:\*\*

1\. Wedding Photography

2\. Homecoming Photography

3\. Event Photography

&nbsp;  - Birthday celebrations

&nbsp;  - Business openings

&nbsp;  - Marketing campaigns

&nbsp;  - Other events



\#### 3.1.2 Package Management



\*\*Requirements:\*\*

\- Each photography sub-category must have three standard packages: Bronze, Silver, Gold

\- Package configuration includes:

&nbsp; - Package name and description

&nbsp; - Base price

&nbsp; - Minimum allowable discount (%)

&nbsp; - Maximum allowable discount (%)

&nbsp; - Package details and inclusions

&nbsp; - Terms and conditions



\*\*User Stories:\*\*

\- As an administrator, I can create, edit, and delete packages for each service category

\- As an administrator, I can set discount ranges for each package

\- As a staff member, I can view available packages when creating quotations



\### 3.2 Customer Management System



\#### 3.2.1 Customer Registration



| Field | Type | Required | Notes |

|-------|------|----------|-------|

| Full Name | Text | Yes | Customer's complete name |

| Primary Contact | Phone | Yes | Main contact number |

| Email Address | Email | Yes | Valid email format |

| WhatsApp Number | Phone | No | Optional communication channel |

| Complete Address | Text | Yes | Full postal address |

| Registration Date | DateTime | Auto | System generated |

| Customer ID | String | Auto | Unique identifier |



\#### 3.2.2 Customer Management Functions

\- Search customers by name, phone, email, or customer ID

\- Update customer information

\- View customer history (events, payments, communications)

\- Merge duplicate customer records

\- Export customer database



\*\*User Stories:\*\*

\- As a staff member, I can quickly find existing customers during event booking

\- As an administrator, I can maintain clean customer records

\- As a staff member, I can view a customer's complete history before making service recommendations



\### 3.3 Event Registration and Management



\#### 3.3.1 Event Type Selection Workflow

1\. Select primary service: Photography or Wedding Car Hire

2\. If Photography selected:

&nbsp;  - Choose sub-category: Wedding, Homecoming, or Events

&nbsp;  - If Events selected: specify event type (Birthday, Opening, Campaign, Other)

3\. Proceed to event details entry



\#### 3.3.2 Event Details Capture



\*\*For Wedding and Homecoming Events:\*\*

\- Couple names (bride and groom)

\- Event date and time

\- Event agenda (PDF upload capability)

\- Selected package (from available options)

\- Base amount (auto-calculated, display-only)

\- Applied discount percentage

\- Final amount after discount

\- Advance payment received

\- Outstanding balance

\- Event venue/location

\- Salon name (if applicable)

\- Special requirements/notes



\#### 3.3.3 Event Status Tracking



| Status | Description | Actions Available |

|--------|-------------|-------------------|

| Inquiry | Initial customer interest | Create quotation, Convert to booking |

| Booked | Confirmed event with advance payment | Update details, Record payments |

| In Progress | Event is currently being executed | Update status, Add notes |

| Completed | Event successfully finished | Generate invoice, Collect feedback |

| Cancelled | Event cancelled by customer or business | Process refunds, Update records |



\### 3.4 Payment Processing System



\#### 3.4.1 Payment Entry Interface



\*\*Search and Selection:\*\*

\- Search events by Customer ID, Customer Name, or Event Date

\- Display event summary with current payment status

\- Show total amount, paid amount, and outstanding balance



\*\*Payment Recording:\*\*

\- Enter payment amount

\- Select payment method (cash, bank transfer, card, cheque)

\- Add payment reference number

\- Record payment date and time

\- Calculate and display updated balance



\#### 3.4.2 Payment Receipt Generation

\- Auto-generate receipt number

\- Include all payment details

\- Display company information and branding

\- Generate PDF format for printing/emailing

\- Store receipt history



\#### 3.4.3 Automated Email Notifications



\*\*Payment Confirmation Email:\*\*

\- Sent immediately after payment recording

\- Includes payment receipt as attachment

\- Confirms updated balance and next payment due date



\*\*Payment Reminder Email:\*\*

\- Automated reminder 7 days before event date

\- Sent only if outstanding balance exists

\- Includes payment instructions and contact information



\### 3.5 Quotation Management



\#### 3.5.1 Quotation Generation



| Content Element | Description |

|-----------------|-------------|

| Company Letterhead | Business branding and contact information |

| Customer Details | Name, contact information, address |

| Event Specifications | Date, location, type of service |

| Package Details | Selected package with inclusions |

| Pricing Breakdown | Itemized costs and totals |

| Discount Applied | Any promotional discounts |

| Terms and Conditions | Service terms and payment conditions |

| Validity Period | Quote expiration date |

| Contact Information | Business contact details |



\#### 3.5.2 Quotation Features

\- PDF generation for download/printing

\- Email quotation directly to customer

\- Track quotation status (sent, viewed, accepted, rejected)

\- Convert quotation to confirmed booking

\- Quotation history and versioning



\### 3.6 Expense Management



\#### 3.6.1 Expense Recording



| Field | Type | Required | Description |

|-------|------|----------|-------------|

| Expense Category | Dropdown | Yes | Equipment, Transportation, Marketing, etc. |

| Expense Description | Text | Yes | Detailed description of expense |

| Amount | Currency | Yes | Total amount spent |

| Date and Time | DateTime | Yes | When expense occurred |

| Receipt Reference | Text | No | Invoice or receipt number |

| Associated Event | Lookup | No | Link to specific event if applicable |

| Payment Method | Dropdown | Yes | Cash, Card, Transfer, etc. |

| Vendor Information | Text | No | Supplier or vendor details |



\#### 3.6.2 Expense Tracking

\- Categorize expenses for better reporting

\- Link expenses to specific events for profitability analysis

\- Track recurring expenses

\- Upload receipt images/documents

\- Monthly/yearly expense summaries



\### 3.7 Staff Management



\#### 3.7.1 Staff Registration



| Field | Type | Required | Notes |

|-------|------|----------|-------|

| Full Name | Text | Yes | Employee's complete name |

| Contact Details | Multiple | Yes | Phone, email, address |

| Role/Position | Dropdown | Yes | Photographer, Driver, Assistant, etc. |

| Hire Date | Date | Yes | Employment start date |

| Skills and Specializations | Text | No | Special abilities or certifications |

| Availability Schedule | Calendar | No | Working hours and days |

| Rate/Salary Information | Currency | No | Compensation details |

| Emergency Contact | Multiple | Yes | Emergency contact information |



\#### 3.7.2 Staff Assignment

\- Assign staff to specific events

\- Track staff workload and availability

\- Generate staff schedules

\- Record staff performance notes



\### 3.8 Reporting and Analytics



\#### 3.8.1 Event Reports

\- Events by category and sub-category

\- Events by date range

\- Event status summary

\- Most popular packages

\- Seasonal trends analysis



\#### 3.8.2 Financial Reports

\- Revenue reports by service type

\- Payment collection summary

\- Outstanding balances report

\- Expense analysis

\- Profit/loss statements

\- Monthly/quarterly/yearly financial summaries



\#### 3.8.3 Customer Reports

\- Customer acquisition reports

\- Customer retention analysis

\- Customer lifetime value

\- Most active customers



\#### 3.8.4 Staff Reports

\- Staff utilization reports

\- Performance tracking

\- Event assignments by staff member



\#### 3.8.5 Export Capabilities

\- All reports exportable in PDF and Excel formats

\- Customizable date ranges and filters

\- Scheduled report generation and email delivery



---



\## 4. Non-Functional Requirements



\### 4.1 Performance Requirements



| Metric | Target | Description |

|--------|--------|-------------|

| System Response Time | < 3 seconds | Standard operations |

| Database Query Response | < 2 seconds | Search operations |

| PDF Generation | < 10 seconds | Reports and receipts |

| System Uptime | 99.5% | Availability requirement |

| Concurrent Users | 20+ | Simultaneous system access |



\### 4.2 Scalability Requirements

\- Support growth to 10,000+ customers

\- Handle 500+ events per month

\- Accommodate additional service categories

\- Support multiple business locations



\### 4.3 Reliability Requirements

\- Automated daily data backups

\- Data recovery capability within 24 hours

\- Error handling and graceful failure recovery

\- Transaction integrity for payment processing



\### 4.4 Usability Requirements

\- Intuitive user interface requiring minimal training

\- Mobile-responsive design for tablet/smartphone access

\- Context-sensitive help and tooltips

\- Keyboard shortcuts for frequent operations

\- Multi-language support capability



---



\## 5. System Architecture



\### 5.1 Architecture Overview

\- Web-based application with responsive design

\- Client-server architecture

\- Database-driven system with relational data model

\- RESTful API design for future integrations



\### 5.2 Technology Stack Recommendations



\*\*Frontend:\*\*

\- Modern web framework (React, Vue.js, or Angular)

\- Responsive CSS framework (Bootstrap, Tailwind CSS)

\- PDF generation library



\*\*Backend:\*\*

\- Server-side framework (Node.js, Python Django, or PHP Laravel)

\- RESTful API design

\- Database ORM for data management



\*\*Database:\*\*

\- Relational database (MySQL, PostgreSQL, or SQL Server)

\- Proper indexing for performance optimization

\- Regular backup procedures



\*\*Email Integration:\*\*

\- SMTP configuration for email notifications

\- Email template management

\- Email delivery tracking



---



\## 9. Security Requirements



\### 9.1 Authentication and Authorization

\- Secure user login with password requirements

\- Role-based access control (Admin, Staff, Read-only)

\- Session management and timeout

\- Password reset functionality



\### 9.2 Data Security

\- Encryption of sensitive customer data

\- Secure payment information handling

\- Access logging and audit trails

\- Regular security updates and patches



\### 9.3 System Security

\- Protection against SQL injection attacks

\- Cross-site scripting (XSS) prevention

\- Input validation and sanitization

\- Secure file upload handling



---



\## 11. Assumptions and Constraints



\### 11.1 Assumptions

\- Users have basic computer literacy

\- Reliable internet connection available

\- Standard web browsers supported (Chrome, Firefox, Safari, Edge)

\- Email infrastructure available for notifications



\### 11.2 Constraints

\- Budget limitations may affect advanced features

\- Integration with existing systems may be limited

\- Third-party service dependencies for email and payments

\- Compliance with local data protection regulations



\### 11.3 Technical Constraints

> 📝 \*\*Note:\*\* Package amounts are auto-calculated and non-editable

\- Discount percentages must comply with package settings

\- Email templates should be configurable by administrators

\- All reports and receipts must be PDF-compatible



---



\## 12. Glossary



| Term | Definition |

|------|------------|

| Event | A booked service (photography session or car hire) |

| Package | A predefined service offering with set pricing |

| Quotation | A formal price estimate provided to potential customers |

| Advance Payment | Partial payment made to secure an event booking |

| Outstanding Balance | Remaining amount due after advance payment |

| Sub-category | Specific type of photography service (wedding, homecoming, events) |

| Staff Assignment | Allocation of team members to specific events |

| Payment Receipt | Official document confirming payment received |

| Event Agenda | Detailed schedule of activities for an event |

| Customer ID | Unique identifier assigned to each registered customer |



---



\## Document Control



\### Revision History



| Version | Date | Author | Changes |

|---------|------|--------|---------|

| 1.0 | 2025-09-09 | \[Your Name] | Initial document creation |

| 1.1 | 2025-09-09 | \[Your Name] | Enhanced formatting and additional requirements |



\### Approval Signatures



| Role | Name | Signature | Date |

|------|------|-----------|------|

| Business Analyst | \[Name] | \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ | \_\_\_\_\_\_\_\_\_\_\_ |

| Technical Lead | \[Name] | \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ | \_\_\_\_\_\_\_\_\_\_\_ |

| Project Manager | \[Name] | \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ | \_\_\_\_\_\_\_\_\_\_\_ |

| Business Owner | \[Name] | \_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_\_ | \_\_\_\_\_\_\_\_\_\_\_ |



---



\*This document is confidential and proprietary.  

Distribution is restricted to authorized project stakeholders only.\*



\*\*© 2025 Photography \& Wedding Car Hire Management System Project\*\*

