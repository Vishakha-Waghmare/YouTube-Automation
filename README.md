# YouTube Automation using Selenium

## Project Overview

This project automates different functionalities of YouTube using Selenium WebDriver with Java. It uses TestNG for test execution and Gradle for project build management.

The project covers automated testing of YouTube sections such as About, Movies & TV, Music, News, and Search functionality.

## Technologies Used

- **Programming Language:** Java 11
- **Automation Tool:** Selenium WebDriver 4.21.0
- **Testing Framework:** TestNG
- **Build Tool:** Gradle
- **Data Handling:** Apache POI (Excel)
- **Browser:** Google Chrome
- **Version Control:** Git and GitHub

## Test Cases Implemented

### TC01 – About Section
- Navigate to the YouTube About page.
- Verify the page URL and About section content.

### TC02 – Movies & TV Section
- Navigate to Movies & TV.
- Locate the Top Selling section.
- Navigate to the last movie in the section.
- Verify its maturity rating and movie category.

### TC03 – Music Section
- Navigate to the Music section.
- Locate the first music section and its rightmost playlist.
- Retrieve the playlist tracks and verify that the number of tracks does not exceed 50.

### TC04 – News Section
- Navigate to the News section.
- Retrieve news post details.
- Validate the available like information.

### TC05 – Search Functionality
- Read search keywords from an Excel file using TestNG DataProvider.
- Search for Movies, Music, Games, India, and UK.
- Continuously scroll through the search results and calculate the combined video views.
- Stop when the total views reach 10 Crore for each search keyword.

## Project Structure

```text
YouTube-Automation/
│
├── gradle/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── demo/
│   │           └── App.java
│   │
│   └── test/
│       ├── java/
│       │   └── demo/
│       │       ├── TestCases.java
│       │       ├── utils/
│       │       │   ├── ExcelDataProvider.java
│       │       │   └── ExcelReaderUtil.java
│       │       └── wrappers/
│       │           └── Wrappers.java
│       │
│       └── resources/
│           ├── data.xlsx
│           └── testng.xml
│
├── build.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

## How to Run the Project

### Prerequisites
- Java JDK 11 or above
- Google Chrome browser
- Internet connection

### Steps
1. Clone the repository:
```bash
git clone https://github.com/Vishakha-Waghmare/YouTube-Automation.git
```
2. Navigate to the project directory:
```bash
cd YouTube-Automation
```
3. Execute the TestNG test suite using Gradle:
```bash
gradlew.bat test
```
4. View the test execution results in:
```text
build/reports/tests/test/index.html
```
## GitHub Repository

[YouTube Automation – GitHub](https://github.com/Vishakha-Waghmare/YouTube-Automation)

## Author

**Vishakha Waghmare**
