# Eclipse and Maven build isolation

The parent POM uses `target/maven-classes` and `target/maven-test-classes` for
ordinary Maven builds. The `eclipse-output` profile activates automatically when
m2e supplies `m2e.version`, retaining Eclipse output in `target/classes` and
`target/test-classes`. Existing classpath files need no manual editing.
Artifacts retain their normal `target` locations. Do not package with the IDE
profile, run concurrent Maven builds in one checkout, or run `clean` while Eclipse
is compiling; use separate checkouts/build trees for concurrent clean builds.

Core package builds always recreate the JAR, then execute `scripts/VerifyJar.java`
before install/deploy. The gate requires source classes and important resources,
and compares compiler output bytes with the archive. Tests skipped does not skip
the gate. Direct `jar:jar`/`install:install` goals bypass lifecycle safeguards.
`BuildArtifactValidationTest` covers complete, metadata-only, stale and incomplete
artifacts. The independent EasyKnack checkout carries the same build utility;
there is no source dependency between the repositories.

An incomplete Core JAR was previously observed. Shared IDE/Maven output was a
possible collision, not a confirmed reconstruction of that historical failure.
