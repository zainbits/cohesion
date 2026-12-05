# Releasing Cohesion

Releases go to Maven Central as `io.github.zainbits:cohesion`, the same way as Meniscus (its `RELEASING.md` has the one-time Sonatype and GPG setup).

1. This repository needs the same four GitHub secrets as Meniscus (Settings > Secrets and variables > Actions): `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD`, `SIGNING_KEY`, `SIGNING_KEY_PASSWORD`.
2. Set `VERSION_NAME` in `gradle.properties`, commit, then tag and push: `git tag v0.1.0 && git push origin v0.1.0`.
3. The Release workflow uploads a signed deployment. Open https://central.sonatype.com/publishing/deployments, check it validated, and press Publish.

A published version cannot be changed or removed. Libraries built on Cohesion (Meniscus, Vitreous) name the version they need, so release Cohesion first and the library after it.
