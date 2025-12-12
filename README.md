# TCG CSV Exporter

**TCG CSV Exporter** is a Java-based tool designed to query the `TCGCSV` endpoint, retrieve all available group and product data, and output the results into a single, well-structured CSV file.

This tool is lightweight, extensible, and intended to support TCG-related data workflows where a flat-file export is required for analysis, import, or archival.

---

## 🔍 Features

- Queries a `TCGCSV` endpoint for real-time data
- Maps `Groups` to their associated `Products`
- Exports all relevant information into a single CSV file
- Built with clean and efficient Java code
- Easily customizable for various TCG platforms

---

## ⚙️ How It Works

1. The application queries the provided endpoint and retrieves:
   - A list of **groups**
   - A list of **products**, mapped to their respective group IDs

2. It then processes this data into a single CSV file, formatting each row with group and product details.

3. The CSV is written to disk and ready for use in any spreadsheet or data pipeline.

---

## 📌 Planned Features

We're just getting started! Future updates will include:

- ✅ **Whitelist/Blacklist support** to include or exclude specific groups
- ✅ **Configuration system** for easy tuning without code changes
- ✅ **Improved placeholder handling** for missing or optional data
- ✅ **Performance improvements** for faster endpoint querying
- ✅ **Unit tests and CI integration** for better stability

---

## 📦 Requirements

- Java 8 or higher (Java 11+ recommended for HttpClient support)
- Internet access to query the endpoint

---

## 🚀 Getting Started

Clone the repository and build the project:

```bash
git clone https://github.com/your-org/tcg-csv-exporter.git
cd tcg-csv-exporter
./gradlew shadowJar