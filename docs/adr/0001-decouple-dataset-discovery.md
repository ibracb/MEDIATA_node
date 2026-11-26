---
# Configuration for the Jekyll template "Just the Docs"
parent: Decisions
nav_order: 1
title: Decouple dataset discovery from storage
status: accepted
date: 2026-11-25
decision-makers: Ibrahim Cherif Barry
informed: Daniel Ibáñez Molero, Catalina Martínez Costa
---
<!-- we need to disable MD025, because we use the different heading "ADR Template" in the homepage (see above) than it is foreseen in the template -->
<!-- markdownlint-disable-next-line MD025 -->
# Decouple dataset discovery from storage

## Context and Problem Statement

The node discovers its datasets by reading directly from a single physical storage
location: the local datasets folder. Knowing *which* datasets exist is therefore
inseparable from knowing *where and how* they happen to be stored, and that scanning
logic lives inside the component that serves dataset operations to the rest of the
system.

As long as discovery is tied to one storage technology, every additional kind of
dataset source — most notably database-backed datasets — would force every
dependent of the dataset list to change, while the validation rules that guard file
access could be duplicated or silently bypassed along the way.

## Decision Drivers

* New dataset sources (most notably database-backed ones) must be able to join the
  node without changing the dependents of the dataset list.
* The dataset list must be a single, unified view for its dependents, no matter how
  many sources back it.
* Discovery logic must be verifiable with a substitutable source, independently of
  the production deployment.

## Considered Options

* Keep direct scanning of the local datasets folder, branching per source inside the
  existing discovery logic
* Introduce a source-agnostic abstraction for dataset discovery, with a composite that
  unifies every registered source
* Build a full connector catalogue as a first-class component of the node

## Decision Outcome

Chosen option: "Introduce a source-agnostic abstraction for dataset discovery,
with a composite that unifies every registered source", because it comes out best
against all three decision drivers: new sources join by providing an implementation
instead of modifying dependents (extensibility), the composite yields a single
unified view, and dependents can be exercised against a substitutable source
(testability) — while meeting them at a fraction of the scope option 3 would demand.

### Design Principles

The decision is grounded in the following design principles:

* *Dependency Inversion* — dependents depend on an abstraction of dataset discovery,
  never on a concrete storage technology.
* *Open/Closed* — new sources extend the node by adding implementations, while
  existing dependents remain closed for modification.
* *Single Responsibility* — listing datasets becomes a concern of its own, separated
  from the component that performs file operations.
* *Interface Segregation* — the agreed contract is minimal: it offers dependents
  exactly what they need to ask for and nothing more.

### Design Patterns

* *Composite* — a single source and the aggregate of all sources are treated
  uniformly, which is what delivers the unified view.
* *Adapter* — each source translates its own storage model (a folder of files today,
  a database tomorrow) into the agreed contract.
* *Dependency Injection* — the concrete source is selected at assembly time, which is
  what makes sources swappable and the whole thing testable.

### Architecture Patterns

* *Ports and Adapters* — dataset discovery is expressed as a contract that the
  application side declares and owns; every source implements it from the
  infrastructure side, which is what keeps the choice of storage behind that
  boundary.

Trade-off acknowledged: the abstraction ships with a single production source today.
That is a conscious YAGNI decision — a little extra indirection now, accepted to
avoid rework when the database connectors arrive, rather than building the full
connector catalogue up front.

### Consequences

* Good, because dependents see a single unified dataset list regardless of how many
  sources back it; catalogue and publishing flows need no awareness of storage.
* Good, because a new source joins by providing an implementation of the agreed
  contract, while dependents of the dataset list remain untouched.
* Bad, because the indirection adds a layer that must be understood before tracing a
  request from the API down to disk or a database.
* Bad, because when several sources are combined there is no defined policy yet for
  how a failing or unavailable source affects the unified list (fail fast vs.
  degrade to partial results).

### Confirmation

* The automated test suite exercises dependents against a substitutable source bound to
  an isolated temporary directory, so discovery behaviour is verified independently of
  the production deployment.
* The standard deployment at the project root seeds sample datasets and publishes
  FAIR metadata on startup, giving an end-to-end check that the unified list still
  drives catalogue publication.
* A design review confirms that no dependent reads the storage directly: every use of
  the dataset list goes through the agreed abstraction.

## Pros and Cons of the Options

### Keep direct scanning of the local datasets folder, branching per source inside the existing discovery logic

The status quo: discovery reads one folder and grows a conditional per source as new
kinds of storage appear.

* Good, because there are no additional abstractions; the flow stays direct and easy
  to follow.
* Good, because the short-term implementation effort is minimal.
* Bad, because every new source forces changes in the dependents of the dataset list,
  breaking the extensibility driver.
* Bad, because each dependent would have to merge sources in its own way, so no single
  unified view can be guaranteed.

### Introduce a source-agnostic abstraction for dataset discovery, with a composite that unifies every registered source

The chosen option: dependents ask an abstraction for "all datasets"; each source
supplies an implementation; a composite merges the results.

* Good, because it meets all three decision drivers at once.
* Good, because dependents remain untouched — only sources are added or swapped.
* Good, because it lays the foundation for the deferred connector catalogue.
* Bad, because it adds a layer compared to a direct read.

### Build a full connector catalogue as a first-class component of the node

The ambitious option: every source registers its datasets *and* its capabilities
(filtering, aggregation, row access…), and the node consults the catalogue before
acting on a source.

* Good, because it is the richest option: sources declare what they can do, not just
  what they contain.
* Good, because its scope is complete — it also covers processing and analytics
  flows, not only listing.
* Bad, because it is a large scope with no database connectors yet to justify it
  (YAGNI).
* Bad, because it delays the problem that needs solving today; the drivers must be
  satisfied now.

## More Information

The natural continuation of this decision is completing the pending integration
points still marked across the system: the processing and analytics flows must learn
to read rows through an adapter that database connectors will later provide, and
Discovery's dataset picker must go through the connector catalogue rather than
direct file metadata. Those pending items are the reason option 3 was deferred
rather than rejected — this ADR supplies the foundation they will build on.

This decision should be re-visited when a second real source type joins the node, or
when sources need to expose capabilities rather than names alone.

---

*Amendment, 2026-11-26: the applied pattern has been corrected from* Repository
*to* Ports and Adapters. *The decision is unchanged — only
the label was wrong: the abstraction returns plain dataset names, not domain
entities, so it does not qualify as a repository. The original wording remains
in the repository history.*