# Purchase Recommendations Specification

## Purpose

Define the POC behavior for calculating, explaining, grouping, exporting, and validating purchase recommendations per SKU. The system generates purchase recommendations, not purchase orders.

## Requirements

### Requirement: Dataset Inputs and Validation

The system MUST process SKU rows with: SKU, description, family, main provider, consolidated current stock, target stock, estimated monthly demand, provider replenishment days, internal replenishment days, and bundle unit. Division MUST be ignored globally.

#### Scenario: Valid required fields
- GIVEN a SKU row with all required fields and valid non-negative numeric values
- WHEN the dataset is processed
- THEN the SKU is eligible for recommendation calculation

#### Scenario: Missing or invalid required field
- GIVEN a SKU row missing any required field or containing invalid numeric data
- WHEN the dataset is processed
- THEN the SKU MUST NOT appear as a purchase recommendation
- AND it MUST appear in the control report with field and reason

#### Scenario: Bundle unit equals one
- GIVEN bundle unit is explicitly present with value `1`
- WHEN the recommendation is calculated
- THEN the bundle unit MUST be considered valid

### Requirement: Recommendation Calculation

The system MUST calculate daily demand as monthly demand / 30, total replenishment days as provider days + internal days, expected consumption as daily demand ? total days, total required stock as target stock + expected consumption, and base suggested quantity as max(0, total required stock - current stock).

#### Scenario: Base quantity greater than zero
- GIVEN valid inputs produce base suggested quantity above zero
- WHEN calculation completes
- THEN the system MUST evaluate bundle multiples

#### Scenario: No purchase need
- GIVEN base suggested quantity equals zero
- WHEN calculation completes
- THEN the SKU MUST NOT appear as a recommendation
- AND it MUST appear in the control report as no purchase needed

### Requirement: Bundle Adjustment and Classification

The system MUST select the nearest bundle multiple, above or below, by percentage difference. It MUST classify 0?20% as normal, 20.01?35% as warning, and above 35% as not recommended. Selected multiple 0 MUST be not recommended.

#### Scenario: Normal recommendation
- GIVEN the selected multiple difference is less than or equal to 20%
- WHEN the recommendation is generated
- THEN final suggested quantity MUST equal the selected multiple
- AND state MUST be normal

#### Scenario: Warning recommendation
- GIVEN the selected multiple difference is between 20.01% and 35%
- WHEN the recommendation is generated
- THEN final suggested quantity MUST equal the selected multiple
- AND state MUST be warning

#### Scenario: Above tolerance
- GIVEN the nearest multiple difference exceeds 35%
- WHEN the recommendation is evaluated
- THEN the SKU MUST NOT appear as a recommendation
- AND it MUST appear in the control report

### Requirement: Views, Export, and Explanation

The system MUST show recommendation detail by SKU, group recommendations by provider + family, export an operational CSV containing only recommended SKUs, and generate a control report for non-recommended SKUs.

#### Scenario: Grouped view
- GIVEN valid recommendations exist
- WHEN the grouped view is requested
- THEN recommendations MUST be grouped by provider + family
- AND warning counts MUST be visible per group

#### Scenario: Operational CSV
- GIVEN recommendations and non-recommended SKUs exist
- WHEN the CSV is exported
- THEN only recommended SKUs MUST be included

#### Scenario: Minimum explanation
- GIVEN a recommendation exists
- WHEN the user reviews its explanation
- THEN calculation inputs, intermediate values, selected multiple, difference, status, final quantity, and reason MUST be shown
