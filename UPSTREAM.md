# Upstream attribution and source-import policy

Primary upstream project: https://github.com/tiann/iDroid  
Upstream owner: tiann and the contributors listed in the upstream repository.  
Upstream license: GPL-3.0-or-later for the project as identified by its current repository license and per-file SPDX notices.

## Current status of this repository

This repository currently contains a ZXH Android app scaffold and compatibility research documents. It is **not yet a complete source fork** of upstream iDroid. No upstream implementation files should be represented as imported until they are actually copied with their history/attribution and per-file license notices preserved.

## When importing upstream source

1. Preserve copyright headers, SPDX identifiers, and the upstream license text.
2. Keep third-party subdirectories under their original licenses. In particular, inspect the upstream license notices for GPU bundles, patches, and helper tools before copying them.
3. Mark every modified upstream file clearly and document the modification date.
4. Keep a record of the exact upstream commit SHA used as the import base.
5. Do not copy Apple firmware, proprietary Apple binaries, decrypted IPSW contents, or code that upstream explicitly excludes.
6. Do not use the iDroid name/logo or Apple's trademarks in a way that suggests endorsement. This project name is ZXH-iOS-26; it is an independent research effort.
7. Follow GPL-3.0-or-later obligations for covered derivative source and provide corresponding source when distributing covered binaries.

## Relationship

ZXH-iOS-26 is an independent community research project. It is not affiliated with, endorsed by, or sponsored by tiann, Apple, Google, or Infinix.
