# Publishing

## GitHub commit pre-releases

`Commit Release` runs on each push to `main` (one build for the tip of the push, not every intermediate commit). You can also run it manually from **Actions → Commit Release → Run workflow** on `main`. No manual tag or personal token is required. Repository rules must allow the publishing job's `GITHUB_TOKEN` to write releases and create `commit-*` tags.

Only enabled targets with `ci.release=true` in `ci.properties` participate. Run these commands from the repository root with the target's JDK to inspect the matrix and reproduce a build:

```powershell
.\scripts\discover-targets.ps1 -ReleaseOnly
.\scripts\build-target.ps1 -Target neoforge-1.21.1 -ReleaseCommit (git rev-parse HEAD)
```

Every selected target must pass `clean build` (including shared and target tests). `stageCommitRelease` copies the production JAR to `build/commit-release/` with the first 12 characters of the commit SHA in the filename, leaving the embedded `mod_version` unchanged. The workflow publishes a GitHub pre-release tagged `commit-<short-sha>` only after all JARs are uploaded. Reruns can resume a draft and skip an already published release. These are test builds, not stable releases or evidence of client/server acceptance. The separate `Verify Common Changes` workflow does not gate them.

## Maven and mod platforms

Each target applies `gradle/target-conventions/publish.gradle`. The shared script publishes the target's Java component to the Sighs Maven repository and derives its Maven coordinates from that target:

```text
groupId:    mod_group_id
artifactId: <mod_name>-<loader>-<minecraft-version>
version:    mod_version
```

A version containing `SNAPSHOT` is sent to `maven-snapshots`; every other version is sent to `maven-releases`. Set credentials only in the publishing shell or CI secret store:

```powershell
$env:SIGHS_PUBLISH_USER = '<username>'
$env:SIGHS_PUBLISH_PASSWORD = '<password>'
```

Build or publish one target from its own directory with the JDK declared in its `ci.properties`:

```powershell
cd targets\fabric-1.20.1
.\gradlew.bat publish
```

The generated POM intentionally omits the target build classpath. Minecraft, loader, mappings, and `common` are packaged or supplied by the runtime rather than exposed as Maven dependencies.

The shared convention script also injects the common resources through the relative path `../../common/src/main/resources`, so every published jar carries the shared assets. For the published artifact it prefers `remapJar` first, then `reobfJar`, and falls back to `jar`.
