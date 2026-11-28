# Apollo MindCare — Mental Health Care Patient Management System (MHC-PMS)

A complete **Java 17+ Swing Desktop Application** engineered with clean OOP architecture (`model`, `service`, `util`, `ui`) and an Apollo Hospitals–inspired UI theme.

## Project Structure

```
mhc-pms-java/
└── src/
    └── com/
        └── mhcpms/
            ├── Main.java
            ├── model/
            │   ├── Admin.java
            │   ├── Appointment.java
            │   ├── AppointmentStatus.java
            │   ├── Department.java
            │   ├── Doctor.java
            │   ├── MedicalRecord.java
            │   ├── Patient.java
            │   ├── Receipt.java
            │   ├── Receptionist.java
            │   ├── RiskLevel.java
            │   ├── Role.java
            │   └── User.java
            ├── service/
            │   ├── Authenticatable.java
            │   ├── DataRepository.java
            │   └── HospitalDatabase.java
            ├── ui/
            │   ├── AdminDashboardFrame.java
            │   ├── BaseDashboardFrame.java
            │   ├── DoctorDashboardFrame.java
            │   ├── PatientDashboardFrame.java
            │   ├── PortalLauncherFrame.java
            │   ├── ReceptionistDashboardFrame.java
            │   └── RoleLoginFrame.java
            └── util/
                ├── RoundedPanel.java
                ├── Theme.java
                └── ValidationUtil.java
```

## Compile & Run from Terminal (JDK 17+)

### macOS / Linux
```bash
cd mhc-pms-java
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.mhcpms.Main
```

### Windows (PowerShell)
```powershell
cd mhc-pms-java
mkdir out -Force
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out com.mhcpms.Main
```

## Run in an IDE

- **IntelliJ IDEA**: `File → Open…` → select `mhc-pms-java` → right-click `src` → `Mark Directory as → Sources Root` → ensure Project SDK is JDK 17+ → open `com.mhcpms.Main` and click **Run**.
- **Eclipse**: `File → New → Java Project` → uncheck default location and point to `mhc-pms-java` (set `src` as source folder, JDK 17+) → right-click `Main.java` → `Run As → Java Application`.
- **VS Code**: Install *Extension Pack for Java* → open `mhc-pms-java` → open `src/com/mhcpms/Main.java` → click **Run** above `main(String[] args)`.

## Demo Login Credentials (Pre-filled in Each Role Login Screen)

| Role | Email | Password |
|---|---|---|
| Patient | `aarav.sharma@patient.org` | `pat123` |
| Doctor | `kavita.rao@apollo-mhc.org` | `doc123` |
| Receptionist | `sneha.desk@apollo-mhc.org` | `rec123` |
| Admin | `admin@apollo-mhc.org` | `admin123` |
