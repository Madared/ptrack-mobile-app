# PTrack Android — Design System

**Repo:** `ptrack-mobile` · **Status:** Authoritative, tier-1 (full system) · **Rev 3 — 2026-11-26**
**Rev 2 amendment:** `Role.Link` is not expressible in Jetpack Compose (pinned ui 1.7.5 — `androidx.compose.ui.semantics.Role` ships only `Button/Checkbox/Switch/RadioButton/Tab/Image/DropdownList`, private constructor, no legal extension). §3.1, §3.8, §3.12 now pin the platform-legal link expression (`Role.Button` + action label / announced suffix); two `a11y.*` registry keys added to §7.2; §11 H3 updated. This substitution is normative — a deviation flag against Rev 1's `Role.Link` wording is void.
**Rev 3 amendment:** English-only identifiers (owner directive, now STYLE §0) bar the Portuguese design-token names pinned by Rev 1–2. **Every token name in §1 and every reference to it in §2–§11 is renamed to its English equivalent; no hex value, ratio, size, or role changes** — this is a naming revision only. The complete old→new map is normative in §1.8; `BrancoSobreSelo`/`sobreSeloFill` collapse into the new explicit `OnSeal` token (§1.1), and the vote mark/tint derivations are now named (`VoteFavorableMark`/`VoteFavorableTint`, …, §1.2). Every Portuguese name in §1.8 is **banned** in design.md, in `:app`, and in any future spec. §7 registry keys (`voto.favoravel`, …) are content keys, not design tokens, and are **out of scope** for Rev 3 — they stay. This revision is normative — any implementer still referencing `Tinta`, `VerdeSelo`, `Regua`, `Etiqueta`, `CorpoUI`, `BarraAtribuicao`, or any other §1.8 left-column name is working from Rev 2 and is out of compliance.
**Sole author:** Designer. Implementers follow this file and never edit it; drift or a changed brief goes back through team-lead.
**Governs:** FR-21, FR-23, FR-24, FR-25, FR-33, FR-35, FR-26 · NFR-1, NFR-2, NFR-5, NFR-6, NFR-11, NFR-13 · API_CONTRACT §2, §3, §4, §5.1–5.9, §7, §8 · SPEC AD-7, AD-9, AD-10, AD-11.
**Read with:** [`../docs/API_CONTRACT.md`](../docs/API_CONTRACT.md) (data shapes — the contract wins), [`../docs/REPO_READINESS.md`](../docs/REPO_READINESS.md) §3 (scope), [`../docs/SPEC.md`](../docs/SPEC.md).

---

## 0. What this app is, in one line

A **citizen's reading copy of the official record**: who the deputados are, what each iniciativa says and where it stands, and how each deputado voted — nothing else. The interface is an archival document viewer, not a news feed, a dashboard, or a campaign.

**The one idea everything hangs from:** PTrack's typography and color each carry a legal obligation.

- **Serif = the record.** PT Serif renders only text that came from the AR and is displayed verbatim, untranslated, in every locale (NFR-11, FR-35).
- **Sans = us.** IBM Plex Sans renders only PTrack's own chrome — labels, buttons, filters, counts — which is what localizes (FR-35).
- **Color = votes, and nothing else.** The five vote values are the only semantic color in the app. Every other surface is ink-on-paper.

A user can tell, at a glance and without reading a disclaimer, which words on the screen are the Republic's and which are ours. That is the identity.

---

## 1. Design tokens

### 1.1 Color — neutrals and brand

Light theme is the reference set; dark is normative too (§1.5). **Every ratio in this file is computed**, not eyeballed: WCAG 2.1 relative luminance, `L = 0.2126R' + 0.7152G' + 0.0722B'` with sRGB linearisation, ratio `= (L_hi + 0.05) / (L_lo + 0.05)`. Worked values for this table: `Ink #1A1D21` L=0.0121, `Paper #F3F4F2` L=0.9015, `Surface #FFFFFF` L=1.0, `InkSoft #5C615C` L=0.1159, `SealGreen #1F5D50` L=0.0870, `SealGreenSoft #2F7D6B` L=0.1630, `RuleStrong #7D827D` L=0.2183, `Selection #E2EBE7` L=0.8130. A new colour pair enters the table with its computation attached, or it does not ship.

| Token | Hex | Role | Contrast |
|---|---|---|---|
| `Paper` | `#F3F4F2` | window background — cool archival paper, deliberately **not** cream | `Ink` on it 15.3:1 |
| `Surface` | `#FFFFFF` | rows, sheets, fields, panels | `Ink` on it 16.9:1 |
| `Ink` | `#1A1D21` | primary text, rules that carry meaning | 15.3:1 on `Paper` |
| `InkSoft` | `#5C615C` | secondary text: meta, dates, helper, disabled labels | 5.7:1 on `Paper`, 6.3:1 on `Surface` |
| `InkMedium` | `#3D4245` | alias — record prose under a heading (event `descricao`) | 9.2:1 on `Paper` |
| `Rule` | `#DFE1DD` | hairline row separators, chip outlines (structural, not a control boundary) | — |
| `Selection` | `#E2EBE7` | selected/pressed fill for chips, list-row pressed state | `Ink` on it 13.9:1 |
| `SealGreen` | `#1F5D50` | **the one brand hue**: app bar, active nav, focus ring, links, primary button, selection mark | `OnSeal` on it 7.7:1; as text on `Paper` 7.0:1, on `Surface` 7.7:1 |
| `SealGreenSoft` | `#2F7D6B` | primary-button fill on dark theme | `OnSeal` on it 4.9:1 |
| `OnSeal` | `#FFFFFF` | text/icon/wordmark on a `SealGreen` or `SealGreenSoft` fill (app bar, primary button, selection mark, active nav) | 7.7:1 on `SealGreen`, 4.9:1 on `SealGreenSoft` — both themes |
| `RuleStrong` | `#7D827D` | control boundaries (field outline, sheet top rule) | 3.9:1 vs `Surface`, 3.5:1 vs `Paper` → passes 1.4.11 |
| `Skeleton` | `#E7E9E6` | loading-skeleton blocks only (decorative, exempt from text contrast) | 1.1:1 vs `Paper` — deliberate |

Rev 3 note: `OnSeal` is now an explicit token. Rev 1–2 wrote "white on it" inline; `:app` had drifted this into `BrancoSobreSelo` / `sobreSeloFill`. Both are retired into `OnSeal` (§1.8). Its ratio is the arithmetic complement of the `SealGreen` row already computed above, so no new colour enters the system.

`SealGreen` is a **desaturated teal-green, not the green of the flag** (`#006600`). The Republic's identity manual derives its mark from the banner's green, red and armillary yellow (source: `dgeste.mec.pt/…/RepublicaPortuguesa_BreveManual.pdf`); adopting that green/red pair as app chrome would read as a state entity and breach NFR-6. This hue cites the civic-green *register* without reproducing state livery. Red is reserved for the vote `against` and never for branding.

### 1.2 Color — the five vote values (normative, closed set)

No other element in the app may use these hues semantically. Chip = tint background + mark foreground. The mark colour is also what the stacked bar, legend dot, and row rule use.

Luminance work for this table: `1E6B43` 0.1117 / `E4F0E9` 0.8470 → 5.5:1 · `A6192E` 0.0900 / `F8E6E9` 0.8245 → 6.2:1 · `7A5600` 0.1082 / `F6EBD8` 0.8403 → 5.6:1 · `5A6069` 0.1156 / `ECEDEF` 0.8462 → 5.4:1 · `6D4A8C` 0.1006 / `F1E9F5` 0.8359 → 5.9:1. Dark: `7FD3A6` 0.5388 / `16301F` 0.0239 → 8.0:1 · `F2A0A9` 0.4655 / `3A1519` 0.0151 → 8.0:1 · `E0B65C` 0.5007 / `33260A` 0.0211 → 7.7:1 · `A9B0B8` 0.4293 / `24272B` 0.0200 → 6.8:1 · `C6A8E0` 0.4539 / `2A2138` 0.0187 → 7.3:1. All ten clear AA (4.5:1) for the `Label` 13sp text these chips carry.

| `vote` (contract §4) | Mark token | Light mark | Light tint | Ratio mark/tint | Dark mark | Dark tint | Ratio |
|---|---|---|---|---|---|---|---|
| `favorable` | `VoteFavorable` | `#1E6B43` | `#E4F0E9` | 5.5:1 | `#7FD3A6` | `#16301F` | 8.0:1 |
| `against` | `VoteAgainst` | `#A6192E` | `#F8E6E9` | 6.2:1 | `#F2A0A9` | `#3A1519` | 8.0:1 |
| `abstention` | `VoteAbstention` | `#7A5600` | `#F6EBD8` | 5.6:1 | `#E0B65C` | `#33260A` | 7.7:1 |
| `absent` | `VoteAbsent` | `#5A6069` | `#ECEDEF` | 5.4:1 | `#A9B0B8` | `#24272B` | 6.8:1 |
| `other` | `VoteOther` | `#6D4A8C` | `#F1E9F5` | 5.9:1 | `#C6A8E0` | `#2A2138` | 7.3:1 |

Each row names a **pair**. In `Color.kt` the two members are `VoteFavorableMark` / `VoteFavorableTint`, `VoteAgainstMark` / `VoteAgainstTint`, `VoteAbstentionMark` / `VoteAbstentionTint`, `VoteAbsentMark` / `VoteAbsentTint`, `VoteOtherMark` / `VoteOtherTint` (light column = the `Mark`, tint column = the `Tint`; dark variants live in the §1.5 theme map under the same names). The `Mark` is also what the stacked bar, legend dot, and row rule use. Rev 3 note: `:app` names like `VotoFavoravelTinta` → `VoteFavorableMark` and `VotoContraTinta` → `VoteAgainstMark` (§1.8).

**Shape carries what colour alone cannot** (protanopia/deuteranopia cover for the green/red pair):

- solid disc `●` — `favorable`, `against`, `abstention`
- hollow disc `○` (1dp outline, tint fill) — `absent`. Absence is not a position; it must never look like a filled choice.
- diamond `◆` — `other` (unclassified / unmapped), so it can never be read as a stance.
- every mark is **always** accompanied by its localized label. A mark alone is a defect (§8.4).

### 1.3 Typography

Two families, split by *provenance*, not by decoration.

| Face | File | Weights | Subsetting | Use |
|---|---|---|---|---|
| **PT Serif** | bundled | 400, 400 italic, 700 | `latin`, `latin-ext` (ã õ ç ê ô á é í ó ú à â) | the **record layer**: deputado names, iniciativa titles, event `tipo`/`descricao`, `raw_vote`, `estado`/`tipo` values, `source_name` |
| **IBM Plex Sans** | bundled | 400, 500, 600 | `latin`, `latin-ext` | the **chrome layer**: app bar labels, nav, filter chips, buttons, field labels, counts, dates, all localized strings |

Derivation: PT Serif was drawn for Portuguese text and is the register of the printed official record; the gazette column is where these long, numbered titles belong. Plex Sans is instrument-grade and neutral — it never competes with the record or with the vote marks. Both are OFL, both bundled.

**Hard rule:** PT Serif renders **only** text that originates outside PTrack — a record value, or the unlocalized wordmark `PTrack`. Every localized registry string, including screen titles and empty/error titles, is Plex Sans. A record value in Plex Sans or a localized string in PT Serif is a fail. This makes NFR-11 visible: the serif words are the Republic's, the sans words are ours, and switching pt-PT ↔ en moves only the sans layer.

Scale (sp, line height in brackets). All sizes are `sp`, so font scale up to 130% reflows rather than clips (§6.4).

| Token | Size / weight / face | LH | Tracking | Where |
|---|---|---|---|---|
| `Wordmark` | 20 / 700 / PT Serif | 26 | 0 | the unlocalized brand name `PTrack`, root tab app bar only |
| `ScreenTitle` | 20 / 600 / Plex Sans | 26 | 0 | app-bar page title (`Deputados`, `Sobre`) — localized chrome |
| `RecordTitle` | 21 / 700 / PT Serif | 28 | −0.1sp | detail-page name / iniciativa title — **record value** |
| `PanelTitle` | 20 / 600 / Plex Sans | 26 | 0 | empty/error panel titles — localized chrome |
| `RecordBody` | 16 / 400 / PT Serif | 24 | 0 | event descriptions, author list, verbatim record prose |
| `RecordItem` | 17 / 400 / PT Serif | 22 | 0 | list-row primary name/title (2-line max) |
| `Label` | 13 / 500 / Plex Sans | 18 | 0 | chrome labels only: chip text, badge text, segmented buttons |
| `LabelRecord` | 13 / 400 / PT Serif | 18 | 0 | small record spans in a label slot: `party.acronym`, `estado`, `tipo` |
| `Meta` | 12 / 400 / Plex Sans | 16 | 0 | chrome meta: dates, counters, helper text, field labels |
| `MetaRecord` | 12 / 400 / PT Serif | 16 | 0 | small record spans: `constituency`, party `name`, `datasets[].name` |
| `Caption` | 11 / 500 / Plex Sans | 14 | 0.1sp | definition-list labels, attribution strip label |
| `VoteNumber` | 20 / 600 / Plex Sans | 24 | 0, `tnum` on | plenary-board counts |
| `BodyUI` | 14 / 400 / Plex Sans | 20 | 0 | About paragraphs, error body |

**Face is chosen by provenance, size is chosen by slot.** A type token whose name contains `Record` is a record value in PT Serif; every other type token is Plex Sans chrome — with one declared exception, `Wordmark` (the unlocalized brand name, serif by §0 rule). When a record value and a chrome label occupy the same slot (a badge showing `PSD`, a row showing `Lisboa`), the record span takes the `Record`-named token and the chrome span takes its own — the two faces sit side by side on the same line, and that seam is the identity. PT Serif ships 400 and 700 only, so record spans at label scale are 400; emphasis on a record span is colour or a rule, never a weight we don't have.

Other constraints: sentence case everywhere (never tracked ALL-CAPS, never an all-caps eyebrow); `tnum`/`FontSizeFeature "tnum"` on every numeral column and counter; record prose line length ≤ 68 characters (the 16dp gutter at 360dp delivers this without a separate measure cap); no italic in headings; italic (`PT Serif 400 italic`) only for a `raw_vote` string quoted inside a chip.

### 1.4 Spacing, shape, density

| Token | Value | Use |
|---|---|---|
| `Gap0` | 0dp | list rows, ledger blocks (flat by design — see §3.1) |
| `Gap1` | 4dp | mark-to-label gap, chip internal icon gap |
| `Gap2` | 8dp | between paired elements, chip row gutters, bar-to-legend |
| `Gap3` | 12dp | chip horizontal padding, grid row gap, card inner vertical gap |
| `Gap4` | 16dp | **screen gutter at every width**; section bottom padding; card inner padding (H) |
| `Gap5` | 20dp | section top padding after a rule |
| `Gap6` | 24dp | major section separation (detail-page blocks), About card |
| `Gap7` | 32dp | hero spacing: detail title to first rule |
| `ChipRadius` | 3dp | chips, badges, small buttons — near-square, a rubber-stamp radius, not a pill |
| `FieldRadius` | 6dp | search field, outlined inputs |
| `SheetRadius` | 10dp (top corners only) | modal bottom sheets |
| `Hairline` | 1dp | hairline rule `Rule` |
| `RuleBold` | 2dp | section rule, active nav indicator, control boundary `RuleStrong` |
| `TouchTarget` | 48dp | minimum tap target, all interactive elements (visual height may be smaller — enforce with `minimumInteractiveComponentSize`) |

**No elevation shadows in this system.** Depth comes from rules and from two flat surfaces (`Paper` behind `Surface`). Sheets and dialogs get a 1dp `RuleStrong` top/edge rule instead of a shadow. Any `tonalElevation`/`shadowElevation`/`elevation()` on a list row, card, or sheet is a §8 fail.

Key dimensions: `TopBar` 64dp · `SearchBar` 52dp · `FilterRow` 40dp · `RecordRow` 68dp (list row, 2 lines) · `AttributionBar` 40dp · `NavBar` 80dp (incl. top safe area) · `VoteBoardBar` 40dp bar height.

### 1.5 Dark theme

| Token | Dark | Notes |
|---|---|---|
| `Paper` | `#121417` | |
| `Surface` | `#1A1D21` | |
| `Ink` | `#EDEFEA` | 14.6:1 on `Surface` |
| `InkSoft` | `#A6ABA6` | 7.3:1 |
| `Rule` | `#2A2E33` | 1.5:1 — structural hairline only, never a control boundary |
| `RuleStrong` | `#666D73` | 3.2:1 vs `Surface` → passes 1.4.11 |
| `Selection` | `#22322E` | |
| `Skeleton` | `#23272B` | loading-skeleton blocks (dark) | |
| `SealGreen` (text/active) | `#8FD3BE` | 9.9:1; filled buttons use `SealGreenSoft` `#2F7D6B` + `OnSeal` text |
| vote marks | §1.2 dark column | dark mark/tint pairs under the same `Vote…Mark` / `Vote…Tint` names |

Dark theme ships. `SealGreen` becomes a light hue for text/marks (never a fill behind small serif text). Vote *hues* keep their identity across themes so a `favorable` green is recognizably the same green in both.

### 1.6 Material You / dynamic color: **off**

`dynamicColorScheme` must not be applied. Rationale, non-negotiable: the five vote colours are the app's only semantic channel and their contrast pairs are computed in §1.2; deriving palette from wallpaper would break those guarantees on some devices and would let a user's phone change the meaning of a recorded vote (§8 fail). Material3 `ColorScheme` is populated from §1.1/§1.2/§1.5 verbatim.

### 1.7 Token structure (Compose-native)

```
ptrack-mobile/
  app/                                  # FR-21 — new Android application module
    src/main/java/net/ptrack/app/
      ui/theme/
        Color.kt        // §1.1, §1.2, §1.5 — all hex values live here and ONLY here
        Type.kt         // §1.3  → object PtrackType
        Dimens.kt       // §1.4  → object PtrackSpacing / PtrackShape / PtrackSizes
        Theme.kt        // PtrackTheme(darkTheme, dynamicColor = false) → Material3 ColorScheme
        VotePalette.kt  // §3.5  → enum VoteStyle(value) { mark, tint, glyph, labelKey }
      ui/component/
        RecordListRow.kt  PartyBadge.kt  LegislatureBadge.kt  SearchField.kt
        FilterChipRow.kt  VoteChip.kt  VoteBoardSummary.kt  DefinitionList.kt
        EventTimeline.kt  AttributionBar.kt  StatePanel.kt  EmptyPanel.kt  ErrorPanel.kt
        PageCounter.kt  SourceLink.kt  LanguageSwitcher.kt
      ui/screen/
        IniciativasScreen.kt  IniciativaDetailScreen.kt
        DeputadosScreen.kt    DeputadoDetailScreen.kt
        SobreScreen.kt
  shared/
    src/commonMain/resources/strings/pt-PT.json   # AD-10 registry (copy in §7 is its seed)
    src/commonMain/resources/strings/en.json
```

Hex literals appear once, in `Color.kt`. Every component in §3 names tokens, never values.

Build alignment with the existing `:shared` module (`shared/build.gradle.kts`): the new `:app` module takes `compileSdk = 35`, `minSdk = 24`, Kotlin `JvmTarget.JVM_17` and AGP `compileOptions` 17/17, and depends on `:shared` for models, the API client, and the AD-10 string registry. Fonts ship as Compose `Font` resources in `res/font` — valid from API 24, so no downloadable-font provider and no runtime network fetch (§9). `local.properties` (`sdk.dir=/root/android-sdk`) stays untracked, per the repo convention.

### 1.8 Rev 3 rename map (normative — every left-column name is banned)

Owner directive: identifiers in code and design tokens must be English (STYLE §0). Values are unchanged; only names move. The right column is the only legal spelling from Rev 3 onward, in `design.md` and in `:app`. The `Screen.kt` file names (`IniciativasScreen.kt`, …) mirror contract/AR domain nouns (`iniciativa` is a domain record type, not a design token) and are out of scope for this map; `:app`'s T9 sweep renames them per the directive's own domain-noun ruling, not by design authority.

| Old (banned) | New | Section |
|---|---|---|
| `Papel` | `Paper` | §1.1, §1.5 |
| `Superficie` | `Surface` | §1.1, §1.5 |
| `Tinta` | `Ink` | §1.1, §1.5 |
| `TintaSuave` | `InkSoft` | §1.1, §1.5 |
| `TintaMedia` | `InkMedium` | §1.1, §3.7 |
| `Regua` | `Rule` | §1.1, §1.5 |
| `Selecao` | `Selection` | §1.1, §1.5 |
| `VerdeSelo` | `SealGreen` | §1.1, §1.5, §2, §3, §6, §9, §11 |
| `VerdeSeloSuave` | `SealGreenSoft` | §1.1, §1.5 |
| `ReguaForte` | `RuleStrong` | §1.1, §1.5 |
| `Esqueleto` | `Skeleton` | §1.1, §1.5, §3.8 |
| `BrancoSobreSelo` / `sobreSeloFill` (`:app` drift) | `OnSeal` (new explicit token, §1.1) | §1.1 |
| `VotoFavoravel` | `VoteFavorable` | §1.2 |
| `VotoContra` | `VoteAgainst` | §1.2 |
| `VotoAbstencao` | `VoteAbstention` | §1.2 |
| `VotoAusente` | `VoteAbsent` | §1.2 |
| `VotoOutro` | `VoteOther` | §1.2 |
| `VotoFavoravelTinta` (`:app` drift) | `VoteFavorableMark` | §1.2 |
| `VotoContraTinta` (`:app` drift) | `VoteAgainstMark` | §1.2 |
| (tint members, previously unnamed) | `Vote…Tint` (`VoteFavorableTint`, …) | §1.2 |
| `MarcaWordmark` | `Wordmark` | §1.3, §2.1 |
| `TituloEcran` | `ScreenTitle` | §1.3, §2.1 |
| `TituloRegisto` | `RecordTitle` | §1.3, §2.3 |
| `TituloEstado` | `PanelTitle` | §1.3, §3.4, §3.8 |
| `CorpoRegisto` | `RecordBody` | §1.3, §3.7, §3.13 |
| `ItemLista` | `RecordItem` | §1.3, §2.3 |
| `Etiqueta` | `Label` | §1.2, §1.3, §2.1, §3 |
| `EtiquetaRegisto` | `LabelRecord` | §1.3, §3.2, §3.5 |
| `Meta` | `Meta` (unchanged — already English) | — |
| `MetaRegisto` | `MetaRecord` | §1.3, §3.13 |
| `Legenda` | `Caption` | §1.3, §3 |
| `NumeroVoto` | `VoteNumber` | §1.3, §3.6 |
| `CorpoUI` | `BodyUI` | §1.3, §2.3(5), §3.8, §3.12, §3.13, §7.5 |
| `Esp0`…`Esp7` | `Gap0`…`Gap7` | §1.4, §3 |
| `RaioChip` | `ChipRadius` | §1.4, §3.4, §3.5 |
| `RaioCampo` | `FieldRadius` | §1.4, §3.3, §3.8, §3.12 |
| `RaioSheet` | `SheetRadius` | §1.4, §3.4 |
| `Filete` | `Hairline` | §1.4, §2.3, §3.1, §3.13 |
| `FileteGrosso` | `RuleBold` | §1.4, §2, §2.3 |
| `AlvoToque` | `TouchTarget` | §1.4 |
| `BarraBusca` | `SearchBar` | §1.4 |
| `LinhaFiltros` | `FilterRow` | §1.4 |
| `LinhaRegisto` | `RecordRow` | §1.4 |
| `BarraAtribuicao` | `AttributionBar` | §1.4, §2, §2.2 |
| `PranchaVotacao` | `VoteBoardBar` | §1.4, §2.3(4) |
| `TopBar`, `NavBar` | unchanged — already English | — |

Kotlin property style follows Compose convention (camelCase `val Ink`, `val SealGreenSoft`, `var FieldRadius`) — the tables here show names, casing is the implementer's `Color.kt`/`Dimens.kt` idiom; the *words* are pinned.

---

## 2. Layout system

Portrait-first, 360–412dp widths. Single column, 16dp gutters → content width 328dp (360) / 380dp (412). No two-pane, no bottom-sheet-as-primary-navigation, no horizontal list of cards.

Fixed frame, top to bottom:

```
┌────────────────────────────────────┐ ─┐ TopAppBar 64dp (SealGreen fill, OnSeal text)
│ PTrack            [ XVII ▾ ]       │ ─┘
├────────────────────────────────────┤ ─┐ sticky work zone (search + filters)
│ …scrolling content…                │  │ rows, flat, 1dp hairlines between them
├────────────────────────────────────┤ ─┐ AttributionBar 40dp (Surface, 1dp top rule)
│ Atualizado  20/11/2026   AR ↗      │ ─┘
├────────────────────────────────────┤ ─┐ NavBar 80dp (Surface, 1dp top rule)
│  Iniciativas    Deputados   Sobre  │ ─┘
└────────────────────────────────────┘
```

Alignment grammar — every screen obeys it:

- **Record text is left-aligned.** Nothing in PT Serif is ever centred or right-aligned.
- **Numbers are right-aligned and tabular** (dates, counts, legislature numerals) in a dedicated right rail.
- **Marks and labels read mark→label→value**, left to right.
- **Vertical rules are the only ornament, and they always mean something**: 1dp `Rule` = "these are separate records"; 2dp `RuleBold` = "a new section begins"; 1dp `RuleStrong` = "this is a control boundary".

### 2.1 App bar + legislature selector

- Left: screen title in `ScreenTitle` Plex Sans 600 `OnSeal` — `Iniciativas`, `Deputados`, `Sobre`. The root tab (`Iniciativas`) shows **`PTrack`** in `Wordmark` PT Serif instead: it is the only unlocalized string in the bar, and the only place the product names itself. Detail pages show the record's own short identity — for a deputado, its surname; for an iniciativa, its number (`12/XVII`) — in `RecordTitle` serif, because that text is a record value, not our label.
- Right: **legislature selector** pill, Plex Sans `Label`, 3dp radius (`ChipRadius`), 1dp white @38% outline, `▾` glyph. Label = Roman numeral of `number` (contract gives `number: 17` → `XVII`); the ongoing legislature (the entry whose `end_date == null`) gets a 4dp white dot before the numeral.
- Options from `GET /legislaturas` sorted `number` desc: `Todas as legislaturas`, then each numeral; the ongoing one is tagged `em curso`. Default selection = the ongoing legislature (`end_date == null`); if none, the highest `number`. Omitting the param is reachable only via `Todas`.
- Detail screens: back arrow left, selector **absent** (a detail belongs to whichever legislature its record says — §3.3 badge), `Sobre` reachable only via nav/tab.

### 2.2 Navigation

`NavigationBar`, three destinations, this order: **Iniciativas · Deputados · Sobre**.

Home is Iniciativas because the API's default order for that endpoint is "most recent activity first" (contract §5.6) — the freshest truth about the parliament is what is being voted on now, and is what a citizen who just read a headline wants. Deputados is the second, lookup-shaped destination.

Rules: active item = `SealGreen` icon+label + 2dp top indicator bar; inactive = `InkSoft`. Selected tab state and scroll position survive process death and return-to-foreground. The `AttributionBar` (§3.9) sits above the nav bar and is present on **all five screens** (FR-23).

### 2.3 Per-screen wireframes

The attribution bar is drawn abbreviated (`AR ↗` stands in for the `source_name` + `↗` run) in the frames below so the ASCII fits the column. Its **normative** content is §3.9: the full `source_name` string, never an abbreviation, since NFR-1 requires the visible attribution to read "Assembleia da República".

**(1) Deputados list** — FR-21, FR-33

```
┌────────────────────────────────────────┐
│ Deputados                 (●) XVII  ▾ │  TopBar — screen title; `PTrack` is
│                                        │  the root-tab title only (§2.1)
├────────────────────────────────────────┤
│ ┌────────────────────────────────────┐ │
│ │ ⌕  Procurar por nome         ✕     │ │  SearchField 52dp, FieldRadius
│ └────────────────────────────────────┘ │
│ [ Partido ▾ ]  [ XVII ▾ ]  [ Lisboa ▾ ]│  FilterChipRow 40dp, h-scroll,
│                                        │  4dp right-bleed = more exist
├────────────────────────────────────────┤  RuleBold (section boundary)
│ Maria Silva                    XVII    │  RecordItem (serif) | rail: badge
│ [PSD]  Lisboa                          │  PartyBadge + Meta
│ ─────────────────────────────────────  │  Hairline
│ António Fernandes              XVI     │
│ [PS]  Porto                            │
│ ─────────────────────────────────────  │
│           … 25 rows per page …         │
├────────────────────────────────────────┤
│ 230 resultados       Página 2 de 10    │  PageCounter (Meta, right rail)
├────────────────────────────────────────┤
│ Atualizado  20/11/2026        AR ↗     │  AttributionBar
├────────────────────────────────────────┤
│  ◉Iniciativas   ○Deputados   ○Sobre    │  NavBar
└────────────────────────────────────────┘
```

Note: the contract publishes `meta.filters.deputados` for **searchable fields only** (`deputados_searchable_fields: ["name"]`) — there is no constituency catalogue. The third chip is therefore drawn only if `/meta` later publishes a `circulo` list; it is shown in the wireframe to demonstrate how a data-driven chip appears, not as a v0 commitment (§8.7, §12.2). In v0, partido + legislatura are the only deputado filters.

**(2) Deputado detail** — FR-21, FR-25

```
┌────────────────────────────────────────┐
│ ‹ Voltar                              │  TopBar (no selector)
├────────────────────────────────────────┤
│ Maria Silva                      XVII │  RecordTitle | mandate badge rail
│ [PSD]  Lisboa                         │  PartyBadge + Meta (no separator
│                                       │  glyph joining the two runs)
│ ┌────────────────────────────────────┐│
│ │ Ficha na Assembleia da República ↗ ││  SourceLink (source_url)
│ └────────────────────────────────────┘│
├════════════════════════════════════════┤  RuleBold
│ Votos                                  │  section label
│ 148 votos registados       Página 1/6  │  Meta + counter, both right-railed
│ ─────────────────────────────────────  │
│ Projeto de Lei n.º 12/XVII  10/03/2026 │  line 1: serif title left, date rail
│ [● Favorável]                          │  line 2: VoteChip
│ ─────────────────────────────────────  │
│ Proposta de Lei n.º 8/XVII  04/03/2026 │
│ [○ Ausente]                            │
│           … 25 per page, auto-load …   │
├────────────────────────────────────────┤
│ Atualizado  20/11/2026        AR ↗     │
├────────────────────────────────────────┤
│  ◉Iniciativas   ●Deputados   ○Sobre    │
└────────────────────────────────────────┘
```

**(3) Iniciativas list** — FR-21, FR-33

```
┌────────────────────────────────────────┐
│ PTrack                    (●) XVII  ▾ │
├────────────────────────────────────────┤
│ ┌────────────────────────────────────┐ │
│ │ ⌕  Procurar título ou n.º      ✕   │ │  placeholder names what ?q matches
│ └────────────────────────────────────┘ │
│ [ Tipo ▾ ]  [ Estado ▾ ]  [ Limpar ]   │  chips from meta.filters; Limpar
│                                        │  appears only when a filter is on
├────────────────────────────────────────┤
│ Projeto de Lei n.º 12/XVII Aprova…  10/03/2026 │  RecordItem 2 lines, tail
│ [Projeto de Lei]  [Em votação]         │  ellipsis; date in right rail
│ Maria Silva (PSD) +3                   │  authors, Meta
│ ─────────────────────────────────────  │
│ Proposta de Lei n.º 31/XVII            │
│ [Proposta de Lei]  [Aprovado]          │
│ Governo                                │
│ ─────────────────────────────────────  │
│ 230 resultados       Página 1 de 10    │
├────────────────────────────────────────┤
│ Atualizado  20/11/2026        AR ↗     │
└────────────────────────────────────────┘
```

`estado` is a neutral outlined chip, never coloured: the state vocabulary differs across legislatures and grows during backfill (contract §5.9, SPEC §8 note 1), so no colour mapping is safe. Only `vote` gets colour.

**(4) Iniciativa detail** — FR-21

```
┌────────────────────────────────────────┐
│ ‹ 12/XVII                             │
├────────────────────────────────────────┤
│ Projeto de Lei n.º 12/XVII Aprova…     │  RecordTitle, 1–4 lines, no clamp
│ [Projeto de Lei]  [Em votação]  XVII   │  badges, then mandate badge
├════════════════════════════════════════┤
│ Autores                                │  Caption
│ Maria Silva (PSD)                      │  RecordBody
│ João Costa (PS)                        │
│ +3 mais                                │  disclosure, expands in place
├════════════════════════════════════════┤
│ Eventos                       10/03/2026│  right rail = date column, tabular
│ │  Votação plenária                    │  2dp rule at x=8dp, 16dp row indent
│ │  Aprovado por unanimidade.           │  (dates right-aligned, text left)
│ │  02/03/2026  Leitura do parecer      │  EventTimeline
│ │  …                                   │
├════════════════════════════════════════┤
│ Votação nominal                        │  ★ the one bold move on this screen
│ ██████████████████░░░░░▒▒▒▒▒          │  VoteBoardBar 40dp stacked bar
│ ● 12   ● 0   ● 0   ○ 3   ◆ 0          │  VoteNumber + mark, 5 slots in fixed
│ Favorável Contra Abstenção Ausente Outro│  order; 0 keeps its slot & dim mark
│ 15 votantes                            │  Meta: chamber denominator omitted
│                                        │  in v0 (§12.1)
│ Lista nominal (230) ›                  │  disclosure → paginated roll-call
├────────────────────────────────────────┤
│ ┌────────────────────────────────────┐ │
│ │ Ficha na Assembleia da República ↗ │ │
│ └────────────────────────────────────┘ │
├────────────────────────────────────────┤
│ Atualizado  20/11/2026        AR ↗     │
└────────────────────────────────────────┘
```

`Lista nominal` rows use the **vote row** variant (§3.1): `deputado_name` (serif) + `[PSD]` badge on line 1 left, `vote_date` in the right rail (`Meta`, `tnum`), `VoteChip` on line 2. Server order is `deputado_name` asc (contract §5.8) — the client must not re-sort or filter locally. `votes_summary` keys are the contract's five values; if the object is absent (no roll-call), the section is not rendered at all — never a zero-filled fake board.

**(5) Sobre (About)** — FR-23, FR-24, FR-26, FR-35

```
┌────────────────────────────────────────┐
│ Sobre                                   │
├────────────────────────────────────────┤
│ Idioma                                  │  Caption
│ [ PT-PT ]  [ EN ]                       │  LanguageSwitcher (segmented, 2)
│ Os nomes, títulos e estados mantêm-se   │  Meta helper: why the record stays
│ em português, tal como publicados.      │  Portuguese (NFR-11, stated to user)
├════════════════════════════════════════┤
│ Fonte dos dados                         │  Caption
│ Assembleia da República               ↗ │  MetaRecord (serif) = source_name
│ Dados de 20/11/2026, 03:12 UTC          │  Meta = data_as_of, full precision
│ Iniciativas: 20/11/2026, 03:12 UTC      │  datasets[] per-name last_updated
├════════════════════════════════════════┤
│ Aviso de não afiliação                  │  Caption
│ O PTrack não é uma aplicação do         │  BodyUI (chrome → Plex Sans)
│ Governo… (verbatim, §7.6)               │
├════════════════════════════════════════┤
│ Privacidade                             │
│ Política de privacidade (RGPD)        ↗ │  SourceLink
│ Atribuição e licenciamento            ↗ │  SourceLink (one link per row;
│ Aviso legal                           ↗ │  never joined with a separator)
├────────────────────────────────────────┤
│ Atualizado  20/11/2026        AR ↗     │
└────────────────────────────────────────┘
```

Language switching is instant and in-app (registry reload, no restart); the whole tree re-composes in the new locale and stays on the same screen. Record values do not move.

---

## 3. Component specs

Each spec: anatomy → states → variants → semantics. Components take **tokens and data**, never colours or literals.

### 3.1 RecordListRow (the ledger row) — used by all four lists

Three list-row variants of one component, all obeying the alignment grammar (record text left, numbers in the right rail):

- **Deputado row** — line 1 = `name` left + `LegislatureBadge` right; line 2 = `PartyBadge` + `constituency` (`Meta`). Both from the row itself, never from the active filter (§3.2).
- **Iniciativa row** — line 1 = `title` left (2-line clamp) + `last_event_date` right (`Meta`, `tnum`); line 2 = `tipo` badge + `estado` badge; line 3 (optional) = authors summary, `Meta`, max 2 names then `+%d mais`. A row with an empty `authors` array omits line 3 entirely.
- **Vote row** (both detail screens) — line 1 = `iniciativa_title` / `deputado_name` left + date right; line 2 = `VoteChip` left (with `PartyBadge` beside it on the roll-call list). Rows navigate; a chip inside a row is inert (§3.5).

Anatomy: `Gap4` H padding · bottom `Hairline` `Rule` full-bleed to gutter. Height `RecordRow` 68dp min (2 lines), 88dp when the title clamps to 2 lines. **Flat: no card, no radius, no shadow, no gap between rows** — a continuous ruled page, because the record is a sequence, not a set of objects.

| State | Treatment |
|---|---|
| Default | `Ink` text, `Rule` hairline |
| Pressed | `Selection` background, 90ms fade in / 140ms out; no scale, no ripple beyond it |
| Focused (TalkBack/D-pad) | 2dp `SealGreen` ring, 2dp outset, 1dp `Rule` remains |
| Partial record | Optional field missing (`party`, `constituency`, `estado`, `last_event_date`) → element omitted entirely and line 2 collapses; never "—" or "N/D" and never a blank gap (contract §1 nullability) |
| Selected/deep-linked | not applicable — rows navigate |
| Long text | 2-line clamp + `…`; detail page always shows full unclamped text |

Semantics: one merged node — `contentDescription = "<name>, <party>, <constituency>, <legislature>"` in reading order — with `Modifier.clickable(role = Role.Button, onClickLabel = <a11y.registo.abrir>)` and `semantics(mergeDescendants = true)`. `Role.Link` does not exist in Compose (see header note); `Role.Button` + `onClickLabel` is the platform-legal substitute: TalkBack announces the row's **action** — "double-tap to open the record" (`abrir o registo`) — not a bare widget type, which is the intent the Rev 1 wording served. Rows open a record; there is no in-row action. Truncation must not hide meaning: if the title clamps, the node appends the full text.

### 3.2 PartyBadge / LegislatureBadge

`PartyBadge` = `ChipRadius` (3dp), 1dp `RuleStrong` outline, `LabelRecord` `Ink` on `Surface`, text = `party.acronym` verbatim (record value → serif). No party colour anywhere — the app is non-partisan by requirement (NFR-6, SPEC §1). Absent `party` → badge not rendered.
`LegislatureBadge` = same geometry, text = Roman numeral of `number` (client-side transform of a record value, so `LabelRecord`; `id` is opaque and never parsed, AD-6). `Meta` size when inline, `LabelRecord` when in a rail.

### 3.3 SearchField — FR-33

Leading `⌕` `InkSoft` · `Label` placeholder naming the actual `?q` scope · trailing clear `✕`, visible only when non-empty · height 52dp (`SearchBar`), `FieldRadius`, 1dp `RuleStrong` outline.
States: unfocused (outline `RuleStrong`) → focused (2dp `SealGreen` outline + label above in `Caption` `SealGreen`) → typing → no-results (`EmptyPanel` below, query echoed) → error (`ErrorPanel` below; the field keeps its text and stays editable) → loading (a 16dp inline progress at the trailing edge replaces `✕`).
Behaviour: 300ms debounce, then `?q=`; IME action `search` fires immediately and cancels the pending debounce; `page` resets to 1 on every query change; empty query removes the param entirely; server-side search only — never client-side filtering of loaded pages (AD-11).

### 3.4 FilterChip + FilterSheet

Chip: `ChipRadius` (3dp), `Label`, height 36dp (visual) with 48dp touch. Unselected: `Surface` fill, 1dp `RuleStrong`, `InkSoft` text. Selected: `Selection` fill, 1.5dp `SealGreen`, `Ink` text, leading `✓`. Disabled (catalogues not yet loaded): 40% alpha, non-interactive, `InkSoft`.
Source of truth for values: `meta.filters.iniciativas.tipo` / `.estado`, `GET /partidos`, `GET /legislaturas`. **No hard-coded option lists, ever** (contract §5.9). Empty catalogue → chip not rendered.
Facets are single-select (the contract documents a single string per param), each with a `Todos` reset. `Limpar` chip appears only when ≥1 facet is active; it clears facets but **never** the search text.
Sheets (`ModalBottomSheet`, `SheetRadius` top-only, 1dp `RuleStrong` top rule): max height 75% of the window, `handle = true`, a title in `PanelTitle` scale, a radio list at 56dp rows, `Caption` labels + serif `LabelRecord` values (filter values are record content), and for parties the `name` in `Meta` under the `acronym`. Sheet content scrolls; the list behind does not.
Combining: search + all facets AND-combine client-side into one query string (§2 of the contract); changing any of them resets `page` to 1 and re-renders the same list component with the same states.

### 3.5 VoteChip — the app's core atomic object

Anatomy, fixed order: **mark → label → optional verbatim**. Height 28dp visual / 48dp touch, `ChipRadius`, tint background (`Vote…Tint`), mark-coloured text (`Vote…Mark`). The label is a localized chrome string (`Label`, Plex Sans); a trailing `raw_vote` is record content (`LabelRecord`, serif italic) — two faces, one chip, and that seam is deliberate.

```
[ ● Favorável ]        vote = favorable
[ ○ Ausente ]          vote = absent   (hollow mark)
[ ◆ Outro «Abstenção» ] vote = other, raw_vote != null  (raw in PT Serif italic, verbatim)
```

Mapping is **only** ever on `vote`. An unknown `vote` value (the enum is additive, contract §8) takes the `other` treatment; any `raw_vote` accompanying it still renders verbatim. `raw_vote` is never switched on, never parsed, never used to choose colour or shape, and never translated; it renders verbatim in serif italic and, when it exceeds 18 characters, is truncated in the chip and shown in full on the row's accessibility node.

States: default · **inert** (a chip inside a row is never individually pressable — only the row navigates; a standalone chip on the board carries no press state at all) · `other` (as above) · `Compact` variant: mark + count only, permitted **only** inside the plenary board, where the legend supplies the label.
Semantics: label text is announced in full; the mark is `Modifier.semantics { invisibleToUser }`-style decoration (`clearAndSetSemantics { }`) so TalkBack reads "Favorável", not "circle green".

### 3.6 VoteBoardSummary (the plenary board) — the one bold move

Anatomy, top to bottom:

1. **Stacked bar**, full content width, `VoteBoardBar` 40dp tall, radius 0. One segment per vote value, widths = count ÷ total known, **fixed order** favorable → against → abstention → absent → other. Segments separated by 1dp `Surface` dividers so adjacent hues never bleed. A zero count contributes 0 width.
2. **Legend row**: five slots in the same fixed order, each = mark + count on one line (`VoteNumber` 600, `tnum`) above its label (`Caption` `InkSoft`). Slots for zero counts **remain visible with a 40%-alpha mark and a "0"** — the absence of a category is itself information.
3. **Footnote** `Meta`: `%d votantes` (the sum of the five counts). The comparative clause `· %d deputados` is **not rendered in v0** — the contract publishes no per-legislature chamber size (§12.1), and an invented denominator is worse than a missing one. If the backend later adds the figure, the clause appears whenever `votantes < chamber`, because an unexplained absence of deputies is a transparency failure in a transparency app. Shipping it with a hard-coded 230 is barred by §8.5 (no invented figure) and §8.19.
4. **Disclosure**: `Lista nominal (<n>) ›` → expands the paginated roll-call below, in place.

Variants: `Full` (detail page, all four parts) · `Compact` (only the stacked bar at 8dp, used if a summary is ever surfaced in a list — planned for v1.1, built now so the component API stays whole).
Semantics: one merged node reading `Favorável 12, contra 0, abstenção 0, ausente 3, outro 0, 15 votantes`; the bar itself is decorative.
Motion: §5.

### 3.7 EventTimeline

2dp `RuleStrong` vertical rule at x = `Gap2`; rows indent `Gap6`. Each event: date in right rail (`Meta`, `tnum`, top-aligned with the first text line — the rule does not disturb the alignment), `tipo` in `RecordItem`-scale PT Serif as the event heading, `descricao` in `RecordBody` using `InkMedium` (the §1.1 alias — never a raw hex, never an `alpha` fade of `Ink`).
Marker: 7dp hollow circle centred on the rule, `Surface` fill, 1.5dp `RuleStrong` stroke. The **latest** event gets a filled `SealGreen` marker — chronology must be readable without counting.
Empty `events` → the section is not rendered (no "Sem eventos" placeholder; absence of recorded events is not an error state).
Order: chronological as returned (contract §5.7 `events` chronological); client never re-sorts.
Semantics: merged node per event, `"<date>. <tipo>. <descricao>"`.

### 3.8 StatePanel family — EmptyPanel, ErrorPanel, LoadingState

All occupy the list area below the filters, never a dialog, never a snackbar-for-fatal, never a full-screen takeover. Same 16dp gutter, same flat page, `Gap6` padding.

`LoadingState` — 6 skeleton rows: line 1 at 62% width, line 2 at 34%, flat blocks in `Skeleton` (§1.1 light / §1.5 dark), static, with **one** 1.2s alpha breath 100→62→100%. No shimmer gradient.

`EmptyPanel` — no illustration, no icon. `PanelTitle` title, `BodyUI` body echoing the user's own query and filters verbatim, then actions (`BodyUI` Plex Sans buttons, `SealGreen` text, 48dp).

`ErrorPanel` — anatomy: `Caption` `InkSoft` code line — the contract code verbatim (`invalid_parameter` / `not_found` / `internal_error` / `service_unavailable`), or `erro.codigo_offline` for a transport failure, which is the one case where the code itself localises (`sem_ligacao` / `no_connection`) because no contract code was ever received — `PanelTitle` title, `BodyUI` body = the **server `error.message` shown verbatim** (FR-25; contract §3 permits direct display; never reworded, never translated, never merged with our copy, and if `message` is blank we show only our localized fallback), `details[]` rendered as a `Meta` list of `field › message` lines when non-empty, then a primary **Tentar de novo** button and a secondary contextual action.

Button, primary (`SealGreen` fill, `OnSeal` `Label` text, `FieldRadius`, height 48dp, H padding `Gap5`) / secondary (outlined 1.5dp `SealGreen`, `Ink` text) / text (`SealGreen` text only). One primary action per state, always.
Semantics: `SemanticsPropertyReceiver.error` set (`Modifier.semantics { error = … }` — an error **property**, not a `Role`; see header note) + live region announcement; focus moves to the retry button on error.

### 3.9 AttributionBar — FR-23, NFR-1, NFR-2

`AttributionBar` height 40dp, `Surface`, 1dp top `RuleStrong`, full width above the nav bar. One line, two runs, left and right:

- **left**: `source_name` verbatim — `Meta`, **PT Serif**, `Ink`, followed by a 14dp `↗` in `SealGreen` (structural "opens the source" mark, §8.13). This is the legal attribution; it is never abbreviated to "AR", never replaced by a logo, never translated, and never a hard-coded literal.
- **right**: `Caption` `InkSoft` label (`Atualizado`) + `data_as_of` formatted `dd/MM/yyyy` in `Meta` `Ink`, `tnum`.

At 360dp the two runs occupy ≈200dp of the 328dp content width, so both fit on one line without truncation; at 130% font scale the label drops and only the date keeps its slot (§6.4). Source: `meta.attribution` of the most recent successful response. **Never hard-coded, never a build-time constant, never the device clock.**
Tap target: the whole bar → `Sobre`, anchored to the `Fonte dos dados` block. Semantics node reads `Fonte: Assembleia da República, dados de 20 de novembro de 2026` (built with `atribuicao.fonte_prefix` + `atribuicao.rotulo` over the live values, never from a literal).
Behaviour on `service_unavailable`/offline: the bar **persists** showing the last known date — the user must still see how stale the on-screen data is. It is the only element that survives an error state.

### 3.10 Pagination

Page-based per contract §2. `page_size` = 25 everywhere. Auto-load the next page when 5 rows from the bottom remain, showing one inline 24dp spinner at the list foot (no skeleton cascade). On the 100-cap: never request > 100 (400 per contract §2).
`PageCounter` footer: `Meta`, left = `total_items` results sentence, right = `Página n de total_pages`, both `tnum`.
`data: []` with `page > 1` (contract: 200, not an error) → footer reads "Fim da lista" and auto-load stops. `total_pages: 0` → the `EmptyPanel`, not a counter.

### 3.11 LanguageSwitcher — FR-35

`SegmentedButton`, one segment per registered locale (two in v0: `pt-PT`, `en`), `Label`, 48dp, selected = `Selection` fill + 1.5dp `SealGreen` + `✓`. Options come from the registry's locale list, not a hard-coded pair, so adding a locale is a new JSON file only (AD-10); the control grows without a code change (§11.G6). Immediately below: the `Meta` helper explaining why record values stay Portuguese. Default `pt-PT`; the choice persists across launches. The control grows to three segments without a code change if a locale file is added (§11.G6).

### 3.12 SourceLink

`Surface` tile, `FieldRadius`, 1dp `Rule` outline, 52dp tall, text `BodyUI` Plex Sans `SealGreen` + trailing `↗` glyph (external-link, not `→`). Opens the browser with `Intent.FLAG_ACTIVITY_NEW_TASK`; no in-app web view in v0 (no trackers, NFR-5). Semantics: `Role.Link` does not exist in Compose (see header note) — the platform-legal link expression is `Modifier.clickable(role = Role.Button)` with one merged node whose `contentDescription = "<label>, <a11y.ligacao.navegador>"`: the label ends with the announced sentence "abre no navegador" / "opens in the browser", always from the `a11y.ligacao.navegador` registry key (§7.2), never a literal (§8.22). The `↗` stays decorative and hidden from a11y (§6.9); the suffix is what makes the destination of the action — an external browser — spoken, not just shown.

### 3.13 DefinitionList

The only place this system puts a label above or beside content it does not otherwise explain (§8.15): a two-column record grid, label column fixed at 96dp `Caption` `InkSoft` (chrome), value column `MetaRecord`/`RecordBody` (record). Row height 40dp min, `Hairline` `Rule` between rows, no vertical rules — the 96dp column gutter is the only separation.

Use it for exactly two things in v0: the Sobre `Fonte dos dados` block (labels `Atualizado`, `Base de dados`, value = `data_as_of` / `datasets[]`) and any future identity fields on a detail page. Values that are absent stay as omitted **rows**, not empty cells (§8.19). If every value in a list is chrome, it is not a definition list — use plain `BodyUI` text instead.

---

## 4. Restraint budget (shipped, enforced every pass)

- **2 typefaces** — PT Serif (record) + IBM Plex Sans (chrome). Neither rotates into a decorative role. No third face, no system-font fallback in branded chrome, no monospace anywhere ("monospace as a stand-in for data" is a rejected tell; tabular figures do that job honestly).
- **One bold move per screen**: (1) Deputados list → the ruled ledger, zero card chrome; (2) Deputado detail → the vote chip as a repeating mark column; (3) Iniciativas list → the two-line record row with a right-aligned date rail; (4) Iniciativa detail → the plenary board; (5) Sobre → the provenance split (live serif `source_name` above a stated-to-the-user i18n rule). Everything else on that screen stays quiet.
- **One orchestrated motion moment per view**: the plenary board's stacked bar. Every other transition is functional state change only.
- **5 vote hues + 1 brand hue + greys.** That is the entire palette. No gradient, no wash, no decorative tint, no illustration, no emoji.
- **Zero shadows, zero rounded-card grids, zero hero images.** No photography at all in v0 — the app ships no data and no brand imagery of its own (NFR-6); assets are the two font families and vector icons only.
- **Before finishing, remove one accessory**: candidate list already cut — party colours, `estado` colour coding, an illustrated empty state, a hemicycle diagram, an animated shimmer skeleton, a district/"near you" prompt (the app has no geographic filter beyond `constituency` text, so such a prompt would promise a filter that does not exist). The hemicycle was cut on purpose: a 230-seat diagram cannot be honest while the chamber-size denominator is not contract-guaranteed (§12.1), and it would decorate data the user came to read.

---

## 5. Motion rules

Duration scale (Material3 easing in brackets): `instant` 0 · `micro` 90ms (standard) · `short` 140ms (`EaseOut`) · `medium` 260ms (`EmphasizedDecelerate`) · `long` 380ms (`EmphasizedAccelerate` for exits).

| Event | Spec |
|---|---|
| Press / ripple | `micro`, 90ms, scale 1.0 |
| Screen push/pop | shared-axis X: enter 260ms `EmphasizedDecelerate` @ 24dp offset, exit 140ms fade. No parallax zoom |
| Tab switch | nav indicator slides 240ms; content swaps **without** animation |
| Filter/search applied | 16dp content fade-up, `short` 140ms, once; skeleton for the fetch; no stagger cascade |
| Chip select | fill+outline cross-fade 140ms |
| Sheet | 320ms decelerate up, 240ms accelerate down |
| **Plenary board (the orchestrated moment)** | segments wipe left→right over 380ms total (per-segment `medium`, 60ms stagger), legend counts `tnum` roll 0→n over 260ms. Plays **once per entry**, on first data arrival — never on re-compose, never on rotation refetch |
| Pull-to-refresh | standard M3 container; on success, if `data_as_of` advanced, the AttributionBar value cross-fades 260ms — freshness visibly refreshes |
| Scroll | no scroll-linked animation, no parallax, no sticky-header shrinking |
| Reduced motion | `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` or the app-level "reduce motion" flag → all durations 0, board renders final, skeletons static, tabs swap flat |

Nothing animates that isn't answering an action or revealing data (§8).

---

## 6. Accessibility (floor — met without being announced)

1. Contrast: all §1.1–§1.2 and §1.5 pairs computed ≥ 4.5:1 body, ≥ 3:1 boundaries. Any new pair must be recomputed and written into the table, not eyeballed.
2. Colour never alone: every vote = mark + shape + localised label (§1.2, §3.5).
3. Touch targets ≥ 48dp (`TouchTarget`); visual-ink-only elements (`PageCounter` text, chips at 36dp) get transparent touch expansion.
4. `sp` throughout; verified at 100% and 130%: 2-line clamps hold, the board legend wraps to a 5→3→2 slot grid without clipping, the ledger row grows to 3 lines rather than ellipsising the name.
5. Every list row, disclosure, chip, and state is reachable by D-pad and screen reader in a predictable order: chrome top-down, record rows in server order, attribution bar last.
6. Focus visible: 2dp `SealGreen` ring, 2dp outset, never `isFocusable = false` shortcuts.
7. Live regions: results count and error text announce politely; the loading skeleton is invisible to TalkBack.
8. Merged semantics on composite rows (§3.1) so a row reads as one statement.
9. Decorative glyphs (`⌕`, `▾`, `✕`, marks) hidden from a11y; their controls carry labels (`Procurar`, "Mostrar legislaturas", "Limpar pesquisa").
10. No autoplay motion on entry except §5's single board.
11. Dark theme and light theme are both tested against items 1–9; dynamic colour off (§1.6).

---

## 7. Content inventory (real, contract-derived)

These strings are the seed for `shared/src/commonMain/resources/strings/*.json` (AD-10 — adding a language is a new file, no code). Keys are lowercase dotted, grouped by surface. **Anything in §7.7 is data, not a string, and never enters the registry.** Rev 3 note: the dotted registry keys below are content keys of the AD-10 registry, not design tokens — the English-only identifier directive's token sweep (STYLE §0 / §1.8) does not touch them.

### 7.1 Chrome and navigation

| Key | pt-PT | en |
|---|---|---|
| `app.name` | PTrack | PTrack |
| `nav.iniciativas` | Iniciativas | Initiatives |
| `nav.deputados` | Deputados | Deputies |
| `nav.sobre` | Sobre | About |
| `nav.back` | Voltar | Back |
| `screen.deputados.title` | Deputados | Deputies |
| `screen.iniciativas.title` | Iniciativas | Initiatives |
| `screen.deputado.votos` | Votos | Votes |
| `screen.iniciativa.eventos` | Eventos | Events |
| `screen.iniciativa.autores` | Autores | Authors |
| `screen.iniciativa.votacao` | Votação nominal | Named vote |
| `screen.sobre.title` | Sobre | About |

### 7.2 Controls, filters, legislature selector

| Key | pt-PT | en |
|---|---|---|
| `search.deputados.placeholder` | Procurar por nome | Search by name |
| `search.iniciativas.placeholder` | Procurar título ou número | Search title or number |
| `search.clear` | Limpar pesquisa | Clear search |
| `filter.partido` | Partido | Party |
| `filter.legislatura` | Legislatura | Legislature |
| `filter.tipo` | Tipo | Type |
| `filter.estado` | Estado | Status |
| `filter.todos` | Todos | All |
| `filter.clear` | Limpar filtros | Clear filters |
| `filter.sheet.partido.title` | Escolher partido | Choose party |
| `filter.sheet.estado.title` | Escolher estado | Choose status |
| `filter.sheet.tipo.title` | Escolher tipo | Choose type |
| `legislatura.opcao.todas` | Todas as legislaturas | All legislatures |
| `legislatura.opcao.emcurso` | em curso | sitting |
| `a11y.legislatura.open` | Mostrar legislaturas | Show legislatures |
| `a11y.registo.abrir` | abrir o registo | open the record |
| `a11y.ligacao.navegador` | abre no navegador | opens in the browser |
| `authors.mais` | +%d mais | +%d more |
| `votacao.lista_disclosure` | Lista nominal (%d) | Named list (%d) |

### 7.3 Vote vocabulary (labels; the marks come from `VotePalette`)

| Key | pt-PT | en | vote |
|---|---|---|---|
| `voto.favoravel` | Favorável | In favour | `favorable` |
| `voto.contra` | Contra | Against | `against` |
| `voto.abstencao` | Abstenção | Abstention | `abstention` |
| `voto.ausente` | Ausente | Absent | `absent` |
| `voto.outro` | Outro | Other | `other` |
| `voto.total` | %d votos registados | %d recorded votes | — |
| `voto.votantes` | %d votantes | %d voting | — |
| `voto.votantes_vs_cadeira` | %d votantes em %d deputados | %d of %d deputies voting | — |

`voto.votantes` is the v0 footnote. `voto.votantes_vs_cadeira` exists in the registry but is **not rendered in v0** — it becomes live only if the backend publishes a per-legislature chamber size (§12.1). Shipping it with a hard-coded 230 is barred by §8.5 (no invented figure) and §8.19.

Note the pt-PT labels reuse the **AR's own register** (`Favorável`, `Abstenção`) so chrome and record read alike; English labels translate *our UI concept* only. The `raw_vote` string beside them is never translated, never re-cased, and never substituted for the label (NFR-11, FR-35).

### 7.4 Lists, counters, dates

| Key | pt-PT | en |
|---|---|---|
| `lista.resultados` | %d resultados | %d results |
| `lista.resultados.unico` | 1 resultado | 1 result |
| `lista.pagina` | Página %d de %d | Page %d of %d |
| `lista.fim` | Fim da lista | End of list |
| `mandato.etiqueta` | mandato | mandate |
| `data.formato` | dd/MM/yyyy | dd/MM/yyyy |
| `data.formato_longo` | d 'de' MMMM 'de' yyyy | d MMMM yyyy |
| `data.utc` | %s, %s UTC | %s, %s UTC |

Sample content (contract §5 examples, rendered verbatim in serif): `Maria Silva` · `PSD` · `Lisboa` · `XVII` · `Projeto de Lei n.º 12/XVII` · `Proposta de Lei n.º 31/XVII` · `Projeto de Resolução n.º 4/XVII` · `Em votação` · `Aprovado` · `Votação plenária` / `Aprovado por unanimidade.` · `10/03/2026` · `20/11/2026, 03:12 UTC`.

### 7.5 Empty states

| Key | pt-PT | en |
|---|---|---|
| `vazio.deputados.titulo` | Nenhum deputado encontrado | No deputies found |
| `vazio.deputados.corpo` | Não há deputados com o nome «%s» nos filtros atuais. | No deputies named “%s” in the current filters. |
| `vazio.deputados.acao_limpar` | Limpar filtros | Clear filters |
| `vazio.deputados.acao_todas` | Procurar em todas as legislaturas | Search all legislatures |
| `vazio.iniciativas.titulo` | Nenhuma iniciativa encontrada | No initiatives found |
| `vazio.iniciativas.corpo` | Não há iniciativas com o título ou número «%s» nos filtros atuais. | No initiatives with the title or number “%s” in the current filters. |
| `vazio.iniciativas.dica` | Os números escrevem-se como «12/XVII». | Numbers look like “12/XVII”. |
| `vazio.listafiltrada.titulo` | Sem resultados | Nothing to show |
| `vazio.deputados.votos` | Sem votos registados | No recorded votes |
| `vazio.deputados.votos.corpo` | Não há votações nominais registadas para este mandato. | No named votes recorded for this mandate. |
| `vazio.iniciativa.eventos.corpo` | *(section hidden — see §3.7)* | *(section hidden)* |
| `vazio.iniciativa.votos` | Sem votação nominal | No named vote |
| `vazio.iniciativa.votos.corpo` | Esta iniciativa não teve votação nominal registada. | This initiative had no recorded named vote. |
| `vazio.meta.titulo` | Filtros indisponíveis | Filters unavailable |
| `vazio.meta.corpo` | O serviço não publicou valores de filtro. A lista está disponível sem filtros. | The service published no filter values. The list is available without filters. |

Every empty title echoes what the user actually typed or selected (the echoed text is a record value interpolated into a chrome sentence, so it is set in `MetaRecord` inside a `BodyUI` line); no generic "nothing here".

### 7.6 Error, loading, and legal copy — FR-24, FR-25, NFR-6

| Key | pt-PT | en |
|---|---|---|
| `erro.titulo` | Não foi possível carregar | Couldn't load that |
| `erro.tentar` | Tentar de novo | Try again |
| `erro.titulo_404` | Registo não encontrado | Record not found |
| `erro.corpo_404` | Este registo já não existe ou mudou de identificador. Volte à lista e procure de novo. | This record no longer exists or its identifier changed. Go back to the list and search again. |
| `erro.titulo_400` | Filtro inválido | Invalid filter |
| `erro.corpo_400` | Um dos filtros deixou de ser aceite pelo serviço. Limpe os filtros e tente de novo. | One of the filters is no longer accepted by the service. Clear the filters and try again. |
| `erro.acao_400` | Limpar filtros | Clear filters |
| `erro.titulo_503` | Dados indisponíveis | Data unavailable |
| `erro.corpo_503` | A camada de dados do serviço não está acessível. Os últimos dados carregados mantêm-se no ecrã. | The service's data layer is unreachable. The last loaded data stays on screen. |
| `erro.titulo_offline` | Sem ligação | No connection |
| `erro.corpo_offline` | O PTrack precisa de ligação para carregar dados. Nada foi guardado no dispositivo. | PTrack needs a connection to load data. Nothing was saved on this device. |
| `erro.codigo_offline` | sem_ligacao | no_connection |
| `erro.detalhe` | Detalhe: %s | Detail: %s |
| `erro.mensagem_servico` | O serviço devolveu: «%s» | The service returned: “%s” |
| `a11y.error.ler` | Erro ao carregar dados | Error loading data |
| `a11y.loading` | A carregar | Loading |

Mock error bodies must be shaped exactly like contract §3 (`{"error": {"code", "message", "details"?}}`) and their `message` values are Portuguese, since the contract requires the message to be suitable for direct display. The mock fixtures used during development are: 400 → `Tamanho de página inválido: deve ser no máximo 100` with `details: [{field: "page_size", message: "must be <= 100"}]`; 404 → `Registo não encontrado`; 503 → `Serviço de dados indisponível`. Whatever the real backend sends replaces these verbatim at runtime — none of these strings live in the registry.

Legal copy — fixed wording, both locales, shipped in the registry. "Verbatim" here means the registry text is final and is never paraphrased or generated at runtime; it is chrome, so it renders in Plex Sans (§8.2), not serif.

| Key | pt-PT | en |
|---|---|---|
| `sobre.fonte.titulo` | Fonte dos dados | Data source |
| `sobre.fonte.atualizado` | Dados de %s | Data as of %s |
| `sobre.naoafiliacao.titulo` | Aviso de não afiliação | Non-affiliation notice |
| `sobre.naoafiliacao.corpo` | O PTrack é uma aplicação independente, de código aberto, sem qualquer ligação à Assembleia da República, a qualquer órgão de soberania, a qualquer partido político ou a qualquer grupo parlamentar. Não representa nem fala em nome de nenhuma destas entidades. Os dados são cópias de registos públicos e podem conter erros da fonte. | PTrack is an independent, open-source application with no connection to the Assembly of the Republic, to any sovereign body, to any political party or parliamentary group. It does not represent or speak for any of them. The data are copies of public records and may contain source errors. |
| `sobre.privacidade.titulo` | Privacidade | Privacy |
| `sobre.privacidade.corpo` | O PTrack não pede contas, não recolhe dados pessoais e não inclui analíticas nem rastreadores de terceiros. | PTrack asks for no account, collects no personal data, and contains no analytics or third-party trackers. |
| `sobre.privacidade.ligacao` | Política de privacidade (RGPD) | Privacy notice (GDPR) |
| `sobre.atribuicao.ligacao` | Atribuição e licenciamento | Attribution and licence |
| `sobre.legal.ligacao` | Aviso legal | Legal notice |
| `sobre.idioma.titulo` | Idioma | Language |
| `sobre.idioma.nota` | Os nomes, os títulos, os estados e os valores de voto são apresentados em português, tal como publicados. Apenas a interface é traduzida. | Names, titles, statuses and vote values are shown in Portuguese, as published. Only the interface is translated. |
| `atribuicao.fonte` | *(not a string — rendered from `source_name`; the a11y prefix `Fonte:` comes from `atribuicao.fonte_prefix`)* | |
| `atribuicao.fonte_prefix` | Fonte: %s | Source: %s |
| `atribuicao.rotulo` | Atualizado | Updated |
| `fonte.ligacao` | Ficha na Assembleia da República | Record on the Assembly of the Republic |

### 7.7 Never a string (data, rendered verbatim in PT Serif)

`name` · `party.acronym` · `party.name` · `constituency` · `title` · `tipo` · `estado` · `events[].tipo` · `events[].descricao` · `raw_vote` · `source_name` · `datasets[].name`. Localising, re-casing, or "cleaning" any of these is an NFR-11 violation (§8), as is wrapping them in our own UI font.

---

## 8. House rules (violations are defects)

1. Record values are displayed exactly as the API returns them: never translated, never machine-translated, never re-cased, never expanded (`PSD` stays `PSD`), never normalised. (NFR-11, FR-35)
2. PT Serif renders only record values (`name`, `title`, `tipo`, `estado`, `events[].*`, `raw_vote`, `source_name`), list-row primaries, detail-page titles, and the unlocalized wordmark `PTrack`. Every localized string — screen titles, empty/error titles, labels, buttons — is Plex Sans. A chrome string in serif or a record value in sans is a fail.
3. Only the five vote values carry semantic colour; `SealGreen` is the only brand hue. `estado`, `tipo`, party, and legislature stay ink and neutral, and every non-record chip, button, and rule stays ink or `SealGreen`. (NFR-6)
4. Colour, shape and text always co-signify a vote. Never a bare colour dot as the sole indicator. (NFR-11 + accessibility)
5. No party colours, no hemiciclo, no seat diagram, no "progress" or "support %" anywhere. The app does not editorialise. (SPEC §1 non-partisan, NFR-6)
6. `source_name` + `data_as_of` visible on all five screens via §3.9; no hard-coded date, no build-time date, no "last updated" from device clock. (FR-23, NFR-1, NFR-2)
7. Filter/search option lists come from `/meta`, `/partidos`, `/legislaturas`. A hard-coded array of `tipo` values is a defect, and a hard-coded `estado` colour map is a defect twice over. (contract §5.9)
8. Switch only on `vote`. Never on `raw_vote`. Unknown `vote` → `other` style. Never crash on an unknown enum or unknown field. (contract §4, §8)
9. `error.message` reaches the user verbatim, in the panel — never a toast, never a stack trace, never a silent retry loop, never our copy replacing theirs. (FR-25)
10. No search without `?q=`. Client-side filtering of loaded pages is banned. (AD-11)
11. Pagination: request `page_size` ≤ 100, reset `page` to 1 on any filter/search/legislature change, never re-sort server order. (contract §2)
12. One primary action per screen state. Two `SealGreen` filled buttons on one screen is a fail.
13. No gradients, no glass/blur, no shadows, no decorative rounded-rect grids, no tracking-caps, no trailing `→` on link/button labels. Permitted directional glyphs, each with a job: `↗` = leaves the app (source links, attribution), `›` = expands or navigates in-app (disclosures, row affordance), `▾` = opens a selector or sheet.
14. Meta strings are not joined with middle dots. `·` is permitted only inside a single localised phrase that states a comparison (`%d votantes · %d deputados`, §7.3) — never as a list separator, never between badge and text, never in the attribution bar.
15. Labels sit above content only where §2/§3 says so (definition lists, sheets, board legend, About blocks). A label the layout already explains is deleted.
16. Single words are never italicised or bolded inside headings; `PT Serif italic` belongs only to a quoted `raw_vote`.
17. No emoji, no illustration, no photography, no analytics, no third-party SDKs. (NFR-5, FR-24/26 posture)
18. Empty is not an error. A `200` with `data: []` renders `EmptyPanel`; only a non-2xx or a transport failure renders `ErrorPanel`.
19. Missing optional fields are omitted, not "fixed" with `—`, `N/D`, `Sem dados`, or a zero.
20. Layout must hold at 360dp without horizontal scroll (filter row scrolls by design), at 130% font scale, and in dark theme.
21. Motion is only §5's; no scattered fade-and-slide on list items, no hover/press scale, no infinite animation.
22. Every user-facing string goes through the registry key; no string literal in a composable. (AD-10)
23. The non-affiliation disclaimer and the privacy-notice link are reachable in ≤ 2 taps from any screen (both on `Sobre`, and `Sobre` is a tab). (FR-24, NFR-6, FR-26)
24. `namespace`/package `net.ptrack.app`; theme entry `PtrackTheme`. No ad-hoc `Color(0x…)` outside `Color.kt`. Design-token identifiers are English per STYLE §0 — any name in the §1.8 left column is a defect in `:app` source.
25. Accessibility is not a polish pass: the §6 list is a build requirement.

---

## 9. Asset inventory (real, with sources)

| Asset | Value / source | Note |
|---|---|---|
| `pt_serif_regular.ttf`, `pt_serif_italic.ttf`, `pt_serif_bold.ttf` | Google Fonts, PT Serif 400, 400 italic, 700 (OFL) | subset `latin,latin-ext`; italic exists **only** to set a quoted `raw_vote` (§3.5) |
| `plex_sans_regular/medium/semibold.ttf` | Google Fonts, IBM Plex Sans 400/500/600 (OFL) | subset `latin,latin-ext` |
| App icon | `SealGreen` field, white ledger rules forming a 3-row list mark | must not contain the AR crest or any state livery (NFR-6); no text in the icon |
| `ic_search`, `ic_clear`, `ic_expand`, `ic_open_in_new`, `ic_check`, `ic_back` | Material Symbols, outlined, 24dp, stroke 1.5 | monochrome `InkSoft`/`OnSeal` only |
| Store listing artwork | not v0; FR-24 items are text, held in `store-listing-draft` worktree | Google Play government-apps declaration must quote §7.6 `sobre.naoafiliacao.corpo` verbatim |
| No other images | — | no photography, no illustrations, no web fonts, no remote assets (NFR-5, no third-party requests beyond the API) |

Font loading: bundled in `res/font`, no network fetch, no `FontFamily.Graphic` remote provider. Fallback chain declared in `Type.kt`.

---

## 10. Reference sites — what is borrowed, what is deliberately not

1. **openAR.pt** (Portuguese parliamentary open data; same subject, same obligations) — *borrowed:* a flat ruled record list instead of cards, date columns right-aligned, an explicit methodology/About destination, and the discipline of letting the data be the content. *Deliberately not:* its palette (`#0f3d2a` + cream `#f4f1ea` + `IBM Plex Mono` + tracked uppercase labels + 2dp rounded cards) — that's the "monospace reads as data" idiom we reject; its party-colour coding, which a non-partisan app must avoid; and its desktop two-pane sidebar, which does not survive a 360dp screen.
2. **quemvotou.pt** (vote-record site; the closest functional peer) — *borrowed:* the idea that the vote is the protagonist and that per-vote context ("most divided vote", party positions) is the reason to open a record. *Deliberately not:* the campaign-poster energy, the party-branded colour field, the editorialising framings, and any hero/graphic-first page. PTrack opens on a legible list of live initiatives, not on a narrative.
3. **GOV.UK Design System** and the **República Portuguesa identity manual** (`portugal.gov.pt` manual; `dgeste.mec.pt` brief manual) — *borrowed:* the civic legibility posture, sentence-case labels, plain-language error copy that names the fix, contrast-first token discipline, and the observation that institutional typography is serif-for-text/sans-for-ui. *Deliberately not:* state livery. We take no flag colours, no crest, no "GOV"-style black bar, and no armillary geometry — NFR-6 forbids looking like the government, and Google Play's government-apps declaration makes that a release condition, not a taste question.

---

## 11. Acceptance checklist (PASS/FAIL — the implementer is held to this)

Verdicts are item-by-item against routed screenshots in `.shots/<item>/`; each verdict names the capture(s). Every item is testable on a 360dp and a 412dp device/emulator, light **and** dark theme, in pt-PT and en.

**Tokens & system**

| # | Check | How to verify |
|---|---|---|
| A1 | No hex literal outside `Color.kt` | grep `0x` / `Color(` in `ui/screen`, `ui/component` |
| A2 | Exactly 2 font families; serif appears only on record values and the wordmark, sans on every localized string | capture any detail page: serif on name/title/badge values, sans on labels, buttons, dates, panel titles |
| A3 | Palette is closed: `Paper #F3F4F2`, `Ink #1A1D21`, `SealGreen #1F5D50`, 5 vote marks, no other hue | sample pixels on 3 screens |
| A4 | Dynamic colour off: same palette with a wallpaper-derived Material You theme active on device | change device wallpaper, relaunch, re-sample |
| A5 | No elevation shadow anywhere; no card radius on list rows | capture list page, inspect row bounds |
| A6 | All numerals tabular (dates, counts, page counters align vertically) | capture two pages of the same list; column edges must align |
| A7 | Rev 3 token names: no banned identifier from the §1.8 left column (`Tinta`, `VerdeSelo`, `Regua`, `Selecao`, `Esqueleto`, `Etiqueta`, `CorpoUI`, `BarraAtribuicao`, `RaioCampo`, `Filete`, `Esp…`, `Voto…`, `BrancoSobreSelo`, `sobreSeloFill`, `VotoFavoravelTinta`, `VotoContraTinta`, …) survives in `design.md`, `Color.kt`, `Type.kt`, `Dimens.kt`, `Theme.kt`, `VotePalette.kt`, or any composable | grep the §1.8 left-column names in `app/src/` — zero hits (case-insensitive for property drift like `sobreSeloFill`) |

**Vote semantics**

| # | Check |
|---|---|
| B1 | Five vote values each render with correct mark + tint + localised label, in both themes (`Vote…Mark` / `Vote…Tint`, §1.2) |
| B2 | `absent` uses the **hollow** mark and never a filled one |
| B3 | `other` with `raw_vote` shows the verbatim Portuguese string in serif italic, unmodified, in the en locale too (G5) |
| B4 | An unknown `vote` value renders as `other` and does not crash (mock-inject `vote: "presente"`) |
| B5 | No colour-only indication: label text sits beside every mark in both locales |
| B6 | Plenary board segment order is fixed favorable→against→abstention→absent→other; zero-count slots stay visible with a dimmed mark and "0" |
| B7 | `votes_summary` absent → board not rendered, no zeros shown |
| B8 | No party colours, no hemicycle, no chamber percentages anywhere; `estado`/`tipo` chips carry no hue (§8.3) |
| B9 | The board footnote reads `%d votantes` only — no hard-coded 230 or other invented denominator (§12.1) |

**Screens & flow**

| # | Check |
|---|---|
| C1 | Home is Iniciativas; nav order Iniciativas · Deputados · Sobre; tab state survives rotation and app return |
| C2 | Legislature selector present on both lists, populated from `/legislaturas`, defaults to the ongoing legislature, includes `Todas as legislaturas` |
| C3 | Selector absent on both detail screens |
| C4 | Deputados row shows name / party badge / constituency / mandate badge from the row's own `legislatura_id`, never from the active filter (§3.1) |
| C5 | Iniciativas row shows title (2-line clamp + `…`), tipo, estado, authors, `last_event_date`; detail shows full unclamped title |
| C6 | Each vote row in the deputado vote history navigates to its iniciativa (`iniciativa_id`) |
| C7 | Roll-call rows in iniciativa detail navigate to the deputado |
| C8 | Event timeline shows `tipo`, `descricao`, right-rail date, latest event filled marker |
| C9 | `source_url` link on both detail screens opens the browser to the AR page |
| C10 | Opening a detail for an unknown id (mock) renders the 404 panel with a working "back to list" action — no crash, no blank page |
| C11 | Sobre reachable in ≤2 taps from every screen and shows disclaimer + privacy-notice link |

**Search & filters (FR-33)**

| # | Check |
|---|---|
| D1 | Both search fields exist and issue `?q=`; placeholder names the actual scope (name / title or number) |
| D2 | 300ms debounce; IME search fires immediately; clear `✕` visible only with text |
| D3 | No client-side filtering of loaded pages — every result change is a network call |
| D4 | Search + party + legislature (or tipo + estado) combine into one request with AND semantics |
| D5 | Any filter/search change resets `page` to 1 |
| D6 | Tipo/estado chips populated from `meta.filters` only; mock an empty catalogue → chip absent, no crash |
| D7 | `Limpar` appears only with ≥1 active filter and does not clear the search text |
| D8 | Diacritic-insensitive search works end-to-end (`silva` finds `Silva`) — server-side, verified against mock/real |

**States (FR-21, FR-25)**

| # | Check |
|---|---|
| E1 | Each list screen demonstrates loading, content, empty, and error — no blank screen, no spinner-forever |
| E2 | Skeleton is 6 flat rows, one alpha breath, no shimmer gradient |
| E3 | `200` + `data: []` → `EmptyPanel`, not `ErrorPanel` |
| E4 | Empty panel echoes the user's own query/filters verbatim in the body |
| E5 | 400, 404, 503, and offline each render their own panel with the code line and the right CTA set |
| E6 | `error.message` shown verbatim, in quotes, without our copy replacing it |
| E7 | `details[]` fields listed when present, each as `field › message` |
| E8 | Retry re-issues the request and the list restores without losing filters/search/scroll-position context |
| E9 | Auto-load next page at 5 rows from bottom; "Fim da lista" on out-of-range page; `page_size` never > 100 |
| E10 | Footer result count matches `total_items` and `total_pages` |
| E11 | A 503 leaves already-loaded content plus the AttributionBar visible — no full-page wipe |
| E12 | No crash, ANR, or stack trace for any contract-conformant error response |

**Attribution (FR-23, NFR-1, NFR-2)**

| # | Check |
|---|---|
| F1 | Attribution bar visible on all five screens, above the nav bar, 40dp, 1dp top rule |
| F2 | Bar reads the **full** `source_name` in PT Serif + `Atualizado` + date; no "AR" abbreviation anywhere |
| F3 | `source_name` + `data_as_of` come from `meta.attribution` of a live response — grep for any date literal in UI code: zero |
| F4 | Bar persists during error and offline states |
| F5 | Tap → Sobre `Fonte dos dados` block, showing full `data_as_of` at UTC precision and `datasets[].last_updated` |
| F6 | Pull-to-refresh advances the date when `data_as_of` advanced |

**i18n (FR-35, NFR-11, AD-10)**

| # | Check |
|---|---|
| G1 | Language switcher on Sobre changes locale instantly, no restart, stays on the same screen |
| G2 | Default locale pt-PT on first launch |
| G3 | In en: names, titles, `estado`, `tipo`, `descricao`, `raw_vote`, `source_name` all remain Portuguese |
| G4 | In pt-PT: no English chrome string survives (audit all §7 keys against rendered screens) |
| G5 | Switching locale changes only Plex Sans spans; every PT Serif span is identical before and after |
| G6 | Adding a locale is a new JSON file + registry entry only — verified by dropping a `fr.json` (no Kotlin change) and seeing it appear |
| G7 | No hard-coded user-facing string literal in any composable |

**Craft floor**

| # | Check |
|---|---|
| H1 | 360dp and 412dp: no horizontal scroll outside the filter row; 16dp gutters intact |
| H2 | 130% font scale: rows grow, nothing clips, board legend reflows to ≤3 slots per line |
| H3 | TalkBack: each row reads as one merged statement and its double-tap action announces `a11y.registo.abrir`; every SourceLink node ends with `a11y.ligacao.navegador`; error announced in a live region; marks not read out as shapes; skeleton invisible; grep for `Role.Link` in `app/`: zero hits (Rev 2 — §3.1, §3.12) |
| H4 | D-pad/keyboard: every control reachable with a visible 2dp `SealGreen` focus ring |
| H5 | Reduced motion (`ANIMATOR_DURATION_SCALE=0`): board renders final, no fades, no shimmer |
| H6 | Contrast spot-check of §1.1/§1.2 pairs (both themes) with an analyzer: text pairs ≥4.5:1, control boundaries ≥3:1 |
| H7 | Only one bold move per screen: no second element competing for primacy (review pass, human judgement, must be argued from the capture) |
| H8 | The app assembles (`:app:assembleDebug`) and launches clean with the mock base URL (NFR-13 gate) |

---

## 12. Open items for team-lead

1. **Chamber-size denominator for the board footnote** (§3.6 item 3): the contract publishes no `deputados` total per legislature, so `230 deputados` cannot be stated honestly. Either (a) the backend adds `meta` sizing info in a v1 additive change, or (b) we compute "votantes" only and drop the second clause. Recommendation: (b) for v0, revisit post-backfill. Nothing ships an invented denominator.
2. **`constituency` filter**: the third filter chip in §2.3(1) exists only if `/meta` publishes it; SPEC §8 note 1 anticipates catalogue drift. Implementers must render filters purely data-driven, so this resolves itself — but the wireframe shows a chip that may not appear in v0. Flagging so QA doesn't file it as a missing feature.
3. **Deep-link / back-stack**: not in FR-21's wording. This system assumes an in-app nav graph with no external deep links in v0; if the store listing wants `ptrack://deputado/<id>` links, the selector/anchor behaviour in §2.1 needs a spec amendment.
4. **Tablet/large-width**: out of scope per the brief (phones 360–412dp). §2.3 layouts must not stretch to a centre-column max width without a design pass — currently unspecified by decision, not oversight.
5. **Rev 3 code sweep (T9)**: `:app` must rename every §1.8 left-column identifier (including the drift names `BrancoSobreSelo`, `sobreSeloFill`, `VotoFavoravelTinta`, `VotoContraTinta`) to the pinned English names; the design doc no longer admits the old spellings. A11y/color-section references are already consistent in this file — no ratio or value changed, so no re-audit of contrast is required, only the §11 A7 grep and a compile.
