# devopsies-java

A Java CLI tool structured with **MVC** to inspect which process owns a local port on Windows, built as a foundation for local DevOps orchestration (Rancher Desktop, Gitea/OpenCode, and SonarQube).

## Milestone 1: Port Lookup (`who <port>`)

Checks active TCP/UDP sockets on Windows using `netstat -ano` and maps owning PIDs to process names via `tasklist`.

### Prerequisites
- Windows (uses `netstat` and `tasklist`)
- JDK 17 or 21+

### Build and Run (Terminal / Git Bash / PowerShell)

From the `portwho-java` root directory:

```bash
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out Main who 135
```

```plaintext
Port 135 is IN USE (1 distinct PID(s)):
PROTO  LOCAL ADDRESS          STATE        PID      PROCESS                NOTES
TCP    0.0.0.0:135            LISTENING    1460     svchost.exe            [system process]
TCP    [::]:135               LISTENING    1460     svchost.exe            [system process]
```