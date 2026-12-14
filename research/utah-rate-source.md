# Utah sales tax rate source and ZIP mapping

Research for issue #2, "Find Utah's rate source and how ZIPs map to it".
Researched 2026-12-14, using tax.utah.gov, le.utah.gov and one secondary source (Avalara, labelled below).
Several fetched pages were cached copies, some fetched 2026-12-12 and some with no date. The newest combined chart I could read is the one **effective April 1, 2026**. I could not open the charts for 2026 Q3, 2026 Q4 or 2027 Q1, so re-check before using these figures.

## Answer in brief

- **Authoritative source:** the Utah State Tax Commission's quarterly **Combined Sales and Use Tax Rates** chart, listed by jurisdiction (county and city or special district, each with a county-city code), not by ZIP. Published as PDFs, plus quarterly downloads that are moving from XLSX to CSV.
- **ZIP mapping:** the state publishes no ZIP-to-rate table. The law maps a 9-digit ZIP+4 (or a 5-digit ZIP when no +4 is available) to a taxing jurisdiction. A 5-digit ZIP can cover several jurisdictions with different rates. 84043 is an example.
- **Lehi 84043:** Standard rate **7.45%** (matches what the user paid). Grocery rate **3.0%**.
- **Grocery rate:** **3.0% statewide** (1.75% state + 1.0% local + 0.25% county option).
- **Change frequency:** rates change only on the first day of a calendar quarter, and a new chart comes out each quarter.

## Findings (observed)

### 1. Where rates are published
- The Tax Commission rates page, https://tax.utah.gov/sales/rates (also at https://tax.utah.gov/?p=3654), offers:
  - the **Combined Sales and Use Tax Rates** chart,
  - the **Other Tax Rates & Fees** chart (transient room, restaurant, vehicle leasing and other taxes owed *on top of* the combined rate),
  - a **Simplified Chart** that combines both.
- The page also shows HTML tables ("Combined Rates 2026-01", "Other Rates 2026-01") with one row per location: location, county, county-city code, total rate, and component columns. The components are ST (state 4.70), SF (state food 1.75), S1 (Medicaid expansion 0.15), LS (local 1.00), CO (county option 0.25), and transit or special codes such as MT, CZ and TN.
- The page says quarterly rate downloads are **moving from XLSX templates to CSV files**, for ADA accessibility.
- Lookup tools named on the page:
  - "Look up sales tax rates" on the Taxpayer Access Point (TAP), searchable by **address or 9-digit ZIP**,
  - a newer tool that searches by county, then by city or special service district.
- PDF charts follow a predictable URL pattern, `.../salestax/rate/YYqNcombined.pdf`, with matching `simple` and `other` files. Examples:
  - https://files.tax.utah.gov/tax/salestax/rate/26q2combined.pdf (effective April 1, 2026; page dated 2/12/2026)
  - https://tax.utah.gov/salestax/rate/25q4combined.pdf
  - https://files.tax.utah.gov/tax/salestax/rate/26q2simple.pdf
- The 26Q2 chart has about **383 jurisdiction rows**. Combined rates range from **6.35% to 10.05%**; the top rate is MIDA MVP – SLC, code 18-301. (Counts come from a model reading of the PDF and are approximate.)

### 2. How a ZIP maps to a rate
- **Sourcing law:** Utah Code 59-12-211 (https://codes.findlaw.com/ut/title-59-revenue-and-taxation/ut-code-sect-59-12-211/).
  - When the buyer receives goods at the seller's business location, the sale happens at the **seller's business location**. Otherwise it happens where the buyer receives the goods.
  - Under subsection (10)(a), the local taxing jurisdiction is the one containing the **nine-digit ZIP** assigned to that location, or the five-digit ZIP if no nine-digit ZIP is available.
- **In-store purchases:** for an in-store purchase, the right rate is the rate where the **store** is, not where the user lives.
- **Out-of-state sellers:** the charts say they should not be used to source sales by out-of-state sellers. Those sellers must use the buyer's ZIP+4 and the Streamlined Sales Tax boundary files instead (26Q2 chart footnote; https://tax.utah.gov/?p=929).
- **No ZIP-keyed table:** the state publishes no 5-digit-ZIP rate table. Its charts are keyed by jurisdiction name and code.
- **One ZIP, several rates — example:** Avalara (secondary source, https://www.avalara.com/us/en/taxrates/state-rates/zip/84043.html) puts 84043 across Lehi, Eagle Mountain, Saratoga Springs and Cedar Pass, and says "Tax rates can vary within a county, a city, or even a ZIP code". The 26Q2 state chart gives these rates for the jurisdictions involved:

  | Jurisdiction | Code | Combined rate |
  |---|---|---|
  | Lehi | 25-066 | 7.45% |
  | Saratoga Springs | 25-098 | 7.45% |
  | Eagle Mountain | 25-030 | 7.45% |
  | Utah County unincorporated | 25-000 | 7.35% |
  | Cedar Fort | 25-019 | 7.35% |
  | Fairfield | 25-035 | 7.35% |

  So one ZIP can hold at least two different rates, 7.45% and 7.35%. Cities also show up under more than one code: Draper has "Draper City South" (25-029) at 7.35% and Draper in Salt Lake County (18-039) at 7.45%.
- **How common:** not verified. No official count of multi-rate ZIPs was found. Since ZIP boundaries are USPS delivery routes, not city limits, it is likely common on city edges and in unincorporated areas (inference).

### 3. Lehi (84043) figures
- **Standard:** **7.45%** in both the 26Q2 PDF and the "2026-01" HTML table.
  - HTML table breakdown: ST 4.70 + S1 0.15 + LS 1.00 + CO 0.25, plus transit and special components.
  - Avalara summarises it as state 4.85 + county 1.0 + city 1.1 + transit 0.5.
- **Grocery:** **3.0%**, the statewide food rate.

### 4. Grocery (unprepared food) rate
- **Statewide 3%:** the 26Q2 chart footnote says "The tax on food and food ingredients is 3.0% statewide", made up of 1.75% state, 1.0% local option and 0.25% county option.
- **Grocery page:** https://tax.utah.gov/sales/food-rate says "The statewide grocery food sales tax rate is 3 percent." Grocery items get the reduced rate; other items in the same sale get the full combined rate.
- **Statute:** Utah Code 59-12-103(2)(c), version effective 7/1/2026 (https://le.utah.gov/xcode/Title59/Chapter12/C59-12-S103_2026050620260701.pdf), sets the state food rate at 1.75%. It contains no contingency for removing that rate.
- **Proposals to cut the food tax:** these come back each year, for example 2026 HB0282 (https://le.utah.gov/Session/2026/bills/introduced/CP%20HB0282%20To%20HB0282S01.pdf). I did not check whether it passed, so watch for this.
- **Prepared food:** restaurant and prepared food is taxed at the full combined rate, and some areas add a restaurant tax of up to 1% (listed on the "Other" chart).

### 5. How often rates change
- **Quarterly only:** rate changes take effect only on the first day of a calendar quarter (Jan 1, Apr 1, Jul 1, Oct 1) under Utah Code 59-12-103(2)(i). The rates page lists changes by quarter, and the Tax Bulletin page carries notices.
- **Changes are frequent but small:** for example, the 26Q2 chart lists new or changed taxes in Grand County, Summit County, Snyderville Basin and several Washington County cities.
- **Lead time:** the 26Q2 chart was dated 2/12/2026, about 7 weeks before it took effect.

## Notes for an offline Android app (recommendations)
- **Key the table by jurisdiction, not ZIP.** Bundle the Combined chart's jurisdiction rows (name, county, code, total rate) and let the user choose the store's city. A ZIP is at most a hint: when a ZIP spans several jurisdictions, offer all of them.
- **Store one constant grocery rate** (3.0%). Don't store a grocery rate per row.
- **Use the official CSV for updates.** Hand updates can come from the quarterly CSV download (replacing XLSX) or the PDF chart. Record the chart's effective date (e.g. "26Q2, effective 2026-04-01") in the app so the user can see when the table is stale. A check each quarter, early in Jan, Apr, Jul and Oct, matches the publishing schedule.
- **Optional trim.** If only a few places matter (e.g. Lehi), a handful of rows plus the 3% grocery rate is enough. The full chart is about 380 rows, which is small enough to bundle.
- **Out of scope for this app:** residential energy (combined rate minus 2.85%) and the "Other" taxes (lodging, restaurant, rental car).

## Unverified or open
- The current (2026 Q4 / 2027 Q1) chart was not reachable, so confirm Lehi's 7.45% against the latest chart.
- Whether any 2026 food-tax change passed or is scheduled.
- No official count of ZIPs that span more than one rate.
- The exact columns of the new CSV download were not seen.
