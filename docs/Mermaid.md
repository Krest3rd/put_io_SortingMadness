classDiagram
direction BT
class AlgorithmResult {
  - List~Object~ sortedData
  - boolean limitReached
  - String algorithm
  - double executionTimeMs
  - long iterationsUsed
  + setAlgorithm(String) void
  + getIterationsUsed() long
  + setExecutionTimeMs(double) void
  + getAlgorithm() String
  + isLimitReached() boolean
  + setIterationsUsed(long) void
  + getSortedData() List~Object~
  + setSortedData(List~Object~) void
  + setLimitReached(boolean) void
  + getExecutionTimeMs() double
}
class BubbleSortStrategy {
  + sort(List~Object~, SortConfig) SortExecutionResult
  + getName() String
}
class HeapSortStrategy {
  + getName() String
  + sort(List~Object~, SortConfig) SortExecutionResult
}
class InsertionSortStrategy {
  + getName() String
  + sort(List~Object~, SortConfig) SortExecutionResult
}
class MergeSortStrategy {
  + getName() String
  + sort(List~Object~, SortConfig) SortExecutionResult
}
class QuickSortStrategy {
  + sort(List~Object~, SortConfig) SortExecutionResult
  - swap(List~Object~, int, int) void
  - quickSort(List~Object~, int, int, SortContext) void
  + getName() String
  - partition(List~Object~, int, int, SortContext) int
}
class SortConfig {
  - Integer maxIterations
  - SortOrder order
  - String property
  + toString() String
  + getProperty() String
  + hasIterationLimit() boolean
  + getMaxIterations() Integer
  + getOrder() SortOrder
}
class SortContext {
  - String property
  - boolean limitReached
  - long iterations
  - SortOrder order
  - long maxIterations
  - hasBudget() boolean
}
class SortExecutionResult {
  - boolean limitReached
  - List~Object~ sortedItems
  - long iterationsUsed
  + getIterationsUsed() long
  + getSortedItems() List~Object~
  + isLimitReached() boolean
}
class SortFactory {
  - Map~String, SortStrategy~ strategiesByName
  + getAllStrategies() List~SortStrategy~
  - normalize(String) String
  + hasStrategy(String) boolean
  + getStrategy(String) SortStrategy
}
class SortOrder {
<<enumeration>>
  +  ASC
  +  DESC
  + valueOf(String) SortOrder
  + values() SortOrder[]
}
class SortRequest {
  - List~Object~ data
  - String algorithmName
  - SortConfig options
  + setAlgorithmName(String) void
  + setData(List~Object~) void
  + toString() String
  + setOptions(SortConfig) void
  + getOptions() SortConfig
  + getData() List~Object~
  + getAlgorithmName() String
}
class SortResponse {
  - List~AlgorithmResult~ results
  + getResults() List~AlgorithmResult~
  + setResults(List~AlgorithmResult~) void
}
class SortService {
  - SortFactory sortFactory
  - getStrategy(String) SortStrategy
  + sort(SortRequest) SortResponse
  - getAlgorithmResult(SortExecutionResult, String, long) AlgorithmResult
}
class SortStrategy {
<<Interface>>
  + sort(List~Object~, SortConfig) SortExecutionResult
  + getName() String
  + shouldSwap(Object, Object, SortOrder) boolean
  + extractValue(Object, String) Object
  + copyItems(List~Object~) List~Object~
  + resolveConfig(SortConfig) SortConfig
  + compareValues(Object, Object, SortOrder) int
}
class SortValidationService {
  - SortFactory sortFactory
  - isScalar(Object) boolean
  - areCompatibleTypes(Class~?~, Class~?~) boolean
  + validate(SortRequest) void
  - validateDataConsistency(List~Object~, String) void
  - validateAlgorithm(String) void
}
class SortingMadnessController {
  - Logger logger
  - SortValidationService sortValidationService
  - SortService sortService
  + sort(SortRequest) ResponseEntity~SortResponse~
}

BubbleSortStrategy  ..>  SortConfig 
BubbleSortStrategy  ..>  SortExecutionResult : «create»
BubbleSortStrategy  ..>  SortStrategy 
HeapSortStrategy  ..>  SortConfig 
HeapSortStrategy  ..>  SortExecutionResult 
HeapSortStrategy  ..>  SortOrder 
HeapSortStrategy  ..>  SortStrategy 
InsertionSortStrategy  ..>  SortConfig 
InsertionSortStrategy  ..>  SortExecutionResult 
InsertionSortStrategy  ..>  SortOrder 
InsertionSortStrategy  ..>  SortStrategy 
MergeSortStrategy  ..>  SortConfig 
MergeSortStrategy  ..>  SortExecutionResult 
MergeSortStrategy  ..>  SortOrder 
MergeSortStrategy  ..>  SortStrategy 
QuickSortStrategy  ..>  SortConfig 
QuickSortStrategy  ..>  SortContext 
QuickSortStrategy  ..>  SortExecutionResult 
QuickSortStrategy  ..>  SortStrategy 
SortConfig  ..>  SortOrder 
QuickSortStrategy  -->  SortContext 
SortContext  ..>  SortConfig 
SortContext  ..>  SortOrder 
SortFactory  ..>  SortStrategy 
SortConfig  -->  SortOrder 
SortRequest "1" *--> "options 1" SortConfig 
SortResponse  ..>  AlgorithmResult 
SortService  ..>  AlgorithmResult 
SortService  ..>  SortExecutionResult 
SortService  ..>  SortFactory 
SortService  ..>  SortRequest 
SortService  ..>  SortResponse 
SortService  ..>  SortStrategy 
SortStrategy  ..>  SortConfig 
SortStrategy  ..>  SortExecutionResult 
SortStrategy  ..>  SortOrder 
SortValidationService  ..>  SortConfig 
SortValidationService  ..>  SortFactory 
SortValidationService  ..>  SortRequest 
SortingMadnessController  ..>  SortRequest 
SortingMadnessController  ..>  SortResponse 
SortingMadnessController  ..>  SortService 
SortingMadnessController  ..>  SortValidationService 
