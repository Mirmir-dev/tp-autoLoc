# Impact faible
* Rename this generic name to match the regular expression '^[A-Z][0-9]?$'. [java:S119]
* Remove this unused "savedClient2" local variable. [java:S1481]
* Explicitly specify the time zone by passing a ZoneId or a Clock to the .now() method. [java:S8688]
* Remove this unused import 'tn.esprit.autoloc.domain.Agence'. [java:S1128]
* ID is not used in the interface. [java:S2326]
* Remove the 'ApiResponses' wrapper from this annotation group [java:S1710]
# Impact moyen

# Impact Important
* Replace this persistent entity with a simple POJO or DTO object. [java:S4684]
* Call transactional methods via an injected dependency instead of directly via 'this'. [java:S6809]
* Add at least one assertion to this test case. [java:S2699]