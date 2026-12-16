# Windows and Ubuntu WSL2

## Start on Windows

Open PowerShell in the repository and check:

```powershell
wsl --list --verbose
java -version
git --version
$env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent (Get-Command javac.exe).Source)
.\mvnw.cmd -v
.\mvnw.cmd -B clean verify
java -jar target/trading-lab.jar smoke
.\scripts\lesson.ps1 01
```

Java 21 is required. The Maven Wrapper downloads the pinned Maven distribution on first use and verifies its checksum. Existing system Maven is optional. Open the root `pom.xml` in IntelliJ and set SDK and Maven runner JDK to Java 21. Build outputs stay under `target/`.

## Set up Linux when ready

In an elevated Windows PowerShell, run `wsl --list --online`, then `wsl --install -d Ubuntu-24.04` if that distro is listed. Restart if prompted, launch Ubuntu and complete the one-time account setup. Verify version 2 with `wsl --list --verbose`. Keep the main practice checkout on Linux's filesystem once WSL is ready. The example assumes G: is mounted at `/mnt/g`. [Microsoft WSL installation](https://learn.microsoft.com/en-us/windows/wsl/install)

```bash
sudo apt update
sudo apt install --no-install-recommends openjdk-21-jdk git ca-certificates curl unzip
mkdir -p ~/src
git clone /mnt/g/Codex/2026-12-16/read-the-attached-master-prompt-completely/outputs/trading-lab ~/src/trading-lab
cd ~/src/trading-lab
./scripts/verify.sh
./scripts/lesson.sh 01
```

Windows IntelliJ can open the project through the WSL path shown by `wslpath -w "$PWD"`. Select a WSL Java 21 SDK/runner. Keep your Windows and Ubuntu checkouts distinct and avoid running independent Maven builds into the same target directory.

Optional `%UserProfile%\.wslconfig` on a 16 GiB host:

```ini
[wsl2]
memory=8GB
processors=8
swap=4GB
```

Save open WSL work before applying via `wsl --shutdown`. Keep roughly 50–80 GB available for later lab profiles. Run one profile at a time. The first five days only require Java 21, Maven Wrapper and Git. [WSL settings](https://learn.microsoft.com/en-us/windows/wsl/wsl-config)

On Windows check default clean build first. A Day 01 `UnsupportedOperationException` is the intended starting failure. A compiler, dependency or wrapper error is an environment issue. Check the first failing cause and the JDK shown by `.\mvnw.cmd -v`.
