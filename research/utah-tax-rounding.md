# How Utah retailers compute and round sales tax on a receipt

Research for issue #3 ("Learn how Utah stores round sales tax"). Researched 2026-12-14.
Goal: make a personal calculator app's totals match a Utah paper receipt.

## Short answer

- **Rounding:** compute tax to the third decimal place, then round to the cent;
  round **up** when the third decimal is greater than 4 (i.e. round half-up on the
  0.5-cent boundary). No bracket table. (Utah Admin. Code R865-19S-117; Pub 25.)
- **Basis:** the **seller chooses** item basis or invoice basis. The rounding may be
  applied to the **combined** state + local rate. So a calculator cannot know a
  given store's choice from the law; it has to be a setting or learned from receipts.
- **Coupons:** store (non-reimbursed) coupons reduce the taxable price;
  manufacturer / third-party-reimbursed coupons do **not** (tax on the pre-coupon price).
- **Grocery vs. standard:** grocery food is taxed at 3% statewide; other items at the
  full combined local rate. Items at different rates must be listed separately on the
  invoice or be identifiable from the seller's records, or the whole sale is taxed
  at the higher rate. The receipt must show the tax collected separately. The law
  does not prescribe a receipt layout (e.g. per-rate subtotals); that is store practice.
- **Penny phase-out:** cash rounding to the nickel happens *after* tax and does not
  change the tax amount; it applies to cash only.

## Findings (observed, with sources)

### 1. Rounding rule

Utah Admin. Code **R865-19S-117**, "Use of Rounding in Determining Sales and Use Tax
Liability Pursuant to Utah Code Ann. Section 59-12-118" (as published by Cornell LII,
retrieved copy dated 2026-10-31):

- (A) Tax computations must be carried to the **third decimal place**, then rounded to
  a whole cent.
- (B) "The tax shall be rounded up to the next cent whenever the third decimal place"
  is greater than four (otherwise it is dropped).
- (C) Sellers **may compute the tax on an item basis or on an invoice basis**.
- (D) The rounding rule **may be applied to the aggregated (combined) state and local
  taxes**.

Source: https://www.law.cornell.edu/regulations/utah/Utah-Admin-Code-R865-19S-117

Utah State Tax Commission **Publication 25** (2025), Reminders, p. 16: "Round tax up to
the next whole cent whenever the third decimal place is greater than four." Pub 25 has
no bracket schedule.
Source: https://files.tax.utah.gov/tax/forms/2025/pub-25.pdf

Note on the statute: **Utah Code 59-12-118 itself does not contain a rounding rule.** It
is the Commission's general authority to administer the chapter and make rules
(justia, 2022 version, effective 3/22/2021). The rounding rule lives in the
administrative rule made under it.
Source: https://law.justia.com/codes/utah/2022/title-59/chapter-12/part-1/section-118
(the le.utah.gov page https://le.utah.gov/xcode/Title59/Chapter12/59-12-S118.html did
not render its text to the fetch tool, so the current official text was not read; a newer
version exists per justia.)

### 2. Streamlined Sales Tax (SST) relation

Utah is an SST member. R865-19S-117 matches the well-known SSUTA Section 324 rounding
rule (third decimal, round up if > 4, item or invoice basis, aggregated rates,
no brackets). **Unverified directly:** I could not retrieve the Section 324 text itself
(the SST site's agreement PDF path returned 404, and the Georgia-hosted copy was cut off
before Section 324). Treat the SST link as consistent background; the Utah rule above is
the binding source for Utah sellers.

The SST "Penny Elimination" page (dated 3/27/2026) says retailers compute tax on the
taxable price and round to the nearest cent under the third-decimal rule, and that
rounding cash totals to the nickel "does not alter the sales tax calculation itself".
Source: https://streamlinedsalestax.org/for-businesses/penny-elimination

### 3. Coupons and discounts

Utah Admin. Code **R865-19S-68**:

- (D) Coupon for which the retailer is **reimbursed by a manufacturer or other third
  party**: the **full sales price including the coupon amount is taxable**.
- (E) "A coupon for which no reimbursement is received is considered to be a discount":
  tax applies to the **net** amount after the coupon.
- (F) "Buy one get one free"-type deals: tax only on the net amount due.
- (G) Fixed-limit coupons (e.g. free meal up to $5): deduct the coupon from the total
  before computing tax.

Source: https://www.law.cornell.edu/regulations/utah/Utah-Admin-Code-R865-19S-68

Statute agrees: Utah Code 59-12-102 "purchase price"/"sales price" includes consideration
from a third party tied to a price reduction (e.g. reimbursed coupons) and excludes a
discount allowed by the seller that is not reimbursed by a third party (subsections
(b)(iv) and (c)(i) in the 2018 Part 1 PDF; numbering may have shifted since).
Source: https://le.utah.gov/xcode/Title59/Chapter12/C59-12-P1_1800010118000101.pdf

Pub 25 p. 16: coupons reimbursed by a third party do not reduce the taxable amount; "An
in-store coupon issued by the seller is considered a reduction in the sales price."
Tax Commission grocery page: purchase price excludes "coupons that are not reimbursed by
a third party."

**Not found:** how a store coupon that covers both grocery and standard-rate items (e.g.
"$5 off a $50 order") is allocated between rate groups. Not addressed in the sources read.

### 4. Grocery (reduced rate) vs. standard items

- Tax Commission, "Grocery Food Sales & Use Tax": "The statewide grocery food sales tax
  rate is 3 percent." Non-grocery items (and prepared food) take the full combined rate
  at the seller's location. Example given: a sale of milk, bread and clothing is split,
  grocery at 3% and clothing at the combined rate. Bundles of food and non-food sold for
  one price are taxed entirely at the combined rate unless the seller keeps separate
  records. Page undated.
  Source: https://tax.utah.gov/sales/food-rate
- Pub 25 (2025): state grocery rate 1.75% plus local, combined 3% throughout Utah;
  prepared food at the full combined rate.
- Utah Admin. Code **R865-19S-4**:
  - (2)(a) "An invoice or receipt issued by a seller shall separately state the sales
    tax collected on the invoice or receipt."
  - (4) Items taxed at **different rates**: the whole purchase is taxed at the higher rate
    unless the seller lists each rate's items separately on the invoice or can identify
    the lower-rate items from its regular records.
  - (5) Over-collected tax must be refunded or remitted.
  Source: https://www.law.cornell.edu/regulations/utah/Utah-Admin-Code-R865-19S-4
- Combined general rates vary by location and quarter; see
  https://tax.utah.gov/sales/rates

**Not found:** any requirement for a specific receipt layout (per-rate tax lines, tax
flags next to items, etc.). How Utah grocery receipts actually display the split is
store/POS practice and was not verified from a primary source.

### 5. Penny phase-out / cash rounding (2025-2026)

Utah Division of Consumer Protection advisory (Nov 10, 2025; heard in Business and Labor
Interim Committee 5/20/2026): "Taxes must be calculated on the actual transaction
amount." "The cash rounding method occurs after the applicable taxes have been applied to
the sale price." Applies to cash only; card payments are not rounded. Not legally binding.
Source: https://le.utah.gov/interim/2026/pdf/00002437.pdf

No 2026 change to the rounding rule was found (2026 SB 162 "Online Sales Tax
Amendments" amends 59-12-102/103/104, not 59-12-118, as far as the readable text shows:
https://le.utah.gov/Session/2026/bills/enrolled/SB0162.xml).

## Inferences and recommendations for the calculator (not law)

1. Implement rounding as `tax = round_half_up(base * combined_rate, 2)` with exact
   decimal arithmetic (never binary floats). Truncating the product to 3 decimals and
   rounding up when the third digit is >= 5 gives the same result as half-up on the
   exact product. The one reading that would differ is rounding to 3 decimals first
   (e.g. 0.0049 -> 0.005 -> 0.01); the rule's wording does not support that double
   rounding, but it does not spell out truncation either.
2. Make **basis** a setting: `invoice` (sum taxable prices per rate group, tax each
   group once, round once per group) or `item` (tax and round each line, then sum).
   Invoice basis per rate group is the natural reading when two rates (3% grocery and
   the local combined rate) appear on one receipt; per-item rounding can differ by a
   few cents on long receipts. A matching receipt is the only way to tell which one a
   store uses.
3. Use the **combined** rate (state + local) for each group, not separate state and local
   rounding.
4. Coupons: mark each coupon as store (reduces base) or manufacturer (does not reduce
   base). Apply store coupons to the item/group they belong to; for order-level store
   coupons spanning both rate groups, allocation is unspecified in the sources (pro rata
   is a reasonable default, but verify against a real receipt).
5. Cash rounding to the nickel, if any, is applied to the final total after tax and
   must not change the tax line.

## Open questions

- Which basis common Utah chains (e.g. grocery POS systems) actually use; needs sample
  receipts.
- Allocation of order-level store coupons across grocery and standard-rate items.
- Current official text of Utah Code 59-12-118 and current effective version of
  R865-19S-117 on rules.utah.gov (Cornell copy is undated as to amendment history).
- Direct text of SSUTA Section 324.
