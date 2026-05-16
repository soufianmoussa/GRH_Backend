# SIRH Modular Monolith Boundaries

## Current state

The backend currently uses technical top-level packages:

- `controller`
- `service`
- `repository`
- `entity`
- `dto`
- `mapper`
- `criteria`
- `specification`
- `seeder`
- `scheduler`
- `config`
- `exception`
- `enums`
- `auth`

Most technical packages already contain business subpackages with the same names. That makes the safest modular migration a package move, not a behavior rewrite.

## Target structure

Keep `com.example.sirh.SirhApplication` in the root package and introduce:

```text
com.example.sirh
  modules
    auth
    agent
    organization
    leave
    career
    skills
    training
    diplomas
    payroll
    finance
    documents
    reference
    communications
    dashboard
  shared
    config
    exception
    storage
    enums
```

Each module owns its web, application, persistence, mapping, criteria, specification, seed, and scheduling classes:

```text
modules.<domain>
  controller
  dto
  entity
  mapper
  repository
  service
  specification
  criteria
  seeder
  scheduler
```

## Domain choices

`auth`: authentication, accounts, roles, tokens, password policy, security filters, audit logs.

`agent`: employee identity and core personnel records: agent, address, spouse/children, bank/pro contact details, agent documents, current situation, prior service, attestations, self edits, modification requests, matricules.

`organization`: organizational structure and assignment: units, posts, functions, managers, affectations, history, activity/post catalogs.

`leave`: leave and absence workflows: leave requests, leave balances, leave types, maternity, sickness/accidents, public holidays.

`career`: career progression and evaluation: movement, advancement, echelon, scale, annual notes, anciennete, act visas.

`skills`: competency repository and agent competencies.

`training`: training/formation consultation and certificates.

`diplomas`: diplomas, institutions, specialties, diploma levels, initial training.

`payroll`: benefits and compensation-like records: primes and indemnities.

`finance`: loans and retirement fund records.

`documents`: object storage and document/profile-picture storage workflow.

`reference`: professional families and jobs, distinctions, and other business reference tables.

`communications`: communication records.

`dashboard`: aggregation/read-model endpoints.

`shared`: technical-only reusable support. This includes Spring config, exception handling, and generic enums until a domain-specific enum can be moved safely.

## Migration plan

1. Create the `modules` and `shared` package structure.
2. Move one clear module first and compile.
3. Move remaining business-domain packages in batches, updating package declarations and imports mechanically.
4. Move technical reusable code into `shared` only when it has no business ownership.
5. Compile after each major migration and run tests at the end.

## Move map

The first migration groups classes by existing business subpackage names:

- `agent`: `agent`, `SituationActuelle`, `ServiceAnterieur`, `DemandeAttestation`, `demandeModification`, `InitialisationMatricules`
- `organization`: `gestionOrganisationelle`, `historiqueAffectation`, `activitespostes`
- `leave`: `demandesConges`, `gestionDesAbsences`, `gestionDesMaternite`, `holidays`
- `career`: `ActeVisa`, `mouvement`, `avancement`, `Echelon`, `echelle`, `notesAnnuelles`, `Anciennetes`
- `skills`: `referentielDesCompetences`, `MesCompetences`
- `training`: `ConsultationFormations`
- `diplomas`: `Diplome`
- `payroll`: `Prime`, `indemnites`
- `finance`: `PretsFinanciers`, `caisseRetraite`
- `reference`: `FamilleEtEmploi`, `famille_professionnelle`, `distinctionsHonorifiques`
- `documents`: `storage`
- `communications`: `communications`
- `dashboard`: `dashboard`
