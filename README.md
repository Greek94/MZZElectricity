# Electricity Bill Estimator

An Android application (Java) that estimates a monthly electricity bill using block tariff rates and a rebate.

**Course:** ICT602 – Mobile Technology and Development (Individual Assignment)
**Developer:** MOHD ZUBIR BIN ZAILANI (2024511651)

## Features
- **Inputs:** month (Spinner), electricity units used in kWh (1 – 1000), rebate (slider, 0% – 5%)
- **Live calculation:** total charges and final cost update instantly as you type or move the slider
- **Save / Reset:** store the current result in a local SQLite database, or clear the form
- **Saved Bills:** list of saved bills showing month and final cost
- **Bill Details:** view all values of a record, edit it (charges are recalculated) or delete it
- **About:** student information, app instructions and a link to this repository
- Input validation with error messages, helpful notices and confirmation before deleting

## Tariff
| Block | Rate |
|---|---|
| 1 – 200 kWh | 21.8 sen/kWh |
| 201 – 300 kWh | 33.4 sen/kWh |
| 301 – 600 kWh | 51.6 sen/kWh |
| 601 – 1000 kWh | 54.6 sen/kWh |

Final cost = Total charges − (Total charges × Rebate %)

## Project structure
| File | Purpose |
|---|---|
| `MainActivity.java` | Main page: inputs, live calculation, Save and Reset |
| `BillCalculator.java` | Block tariff and rebate formula |
| `DataHelper.java` | SQLite database (create, read, update, delete) |
| `Bill.java` | Model for one saved bill |
| `HistoryActivity.java` | List of saved bills (ListView) |
| `DetailActivity.java` | Bill details with update and delete |
| `AboutActivity.java` | About page with clickable GitHub link |
| `BillCalculatorTest.java` | Unit tests for the formula |

## Build
Open the project in Android Studio and run it on a device or emulator (minimum Android 7.0, API 24).
