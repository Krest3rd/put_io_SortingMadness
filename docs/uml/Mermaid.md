classDiagram
direction BT
class AlgorithmResult {
  - List~Object~ sortedData
  - String algorithm
  - long iterationsUsed
  - boolean limitReached
  - double executionTimeMs
}
class SortConfig {
  - SortOrder order
  - String property
  - Integer maxIterations
  + hasIterationLimit() boolean
}
class SortExecutionResult {
  - List~Object~ sortedItems
  - long iterationsUsed
  - boolean limitReached
}
class SortFactory {
  - Map~String, SortStrategy~ strategiesByName
  + hasStrategy(String) boolean
  - normalize(String) String
}
class SortOrder {
<<enumeration>>
  +  DESC
  +  ASC
  + valueOf(String) SortOrder
  + values() SortOrder[]
}
class SortRequest {
  - List~Object~ data
  - String algorithmName
  - SortConfig options
}
class SortResponse {
  - List~AlgorithmResult~ results
}
class SortService {
  - SortFactory sortFactory
  + sort(SortRequest) SortResponse
}
class SortStrategy {
<<Interface>>
  + extractValue(Object, String) Object
  + sort(List~Object~, SortConfig) SortExecutionResult
  + compareValues(Object, Object, SortOrder) int
  + resolveConfig(SortConfig) SortConfig
  + copyItems(List~Object~) List~Object~
  + shouldSwap(Object, Object, SortOrder) boolean
}
class SortValidationService {
  - SortFactory sortFactory
  - areCompatibleTypes(Class~?~, Class~?~) boolean
  + validate(SortRequest) void
  - validateAlgorithm(String) void
  - validateDataConsistency(List~Object~, String) void
  - isScalar(Object) boolean
}
class SortingMadnessController {
  - Logger logger
  - SortValidationService sortValidationService
  - SortService sortService
  + sort(SortRequest) ResponseEntity~SortResponse~
}

SortConfig "1" *--> "order 1" SortOrder 
SortFactory "1" *--> "strategiesByName *" SortStrategy 
SortConfig  -->  SortOrder 
SortRequest "1" *--> "options 1" SortConfig 
SortResponse "1" *--> "results *" AlgorithmResult 
SortService  ..>  SortExecutionResult 
SortService "1" *--> "sortFactory 1" SortFactory 
SortService  ..>  SortRequest 
SortService  ..>  SortResponse : «create»
SortService  ..>  SortStrategy 
SortStrategy  ..>  SortConfig : «create»
SortStrategy  ..>  SortExecutionResult 
SortStrategy  ..>  SortOrder 
SortValidationService  ..>  SortConfig 
SortValidationService "1" *--> "sortFactory 1" SortFactory 
SortValidationService  ..>  SortRequest 
SortingMadnessController  ..>  SortRequest 
SortingMadnessController  ..>  SortResponse 
SortingMadnessController "1" *--> "sortService 1" SortService 
SortingMadnessController "1" *--> "sortValidationService 1" SortValidationService 
