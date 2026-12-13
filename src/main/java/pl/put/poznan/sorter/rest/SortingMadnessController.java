package pl.put.poznan.sorter.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.dto.SortResponse;
import pl.put.poznan.sorter.service.SortService;
import pl.put.poznan.sorter.service.SortValidationService;


@RestController
@RequestMapping("/sort")
public class SortingMadnessController {

    private static final Logger logger = LoggerFactory.getLogger(SortingMadnessController.class);

    private final SortService sortService;
    private final SortValidationService sortValidationService;

    @Autowired
    public SortingMadnessController(SortService sortService, SortValidationService sortValidationService) {
        this.sortService = sortService;
        this.sortValidationService = sortValidationService;
    }

    @RequestMapping(method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<SortResponse> sort(@RequestBody SortRequest request) {
        if (logger.isDebugEnabled()) {
            logger.debug("Received sort request: {}", request);
        }

        this.sortValidationService.validate(request);
        SortResponse response = sortService.sort(request);

        if (logger.isDebugEnabled()) {
            logger.debug("Sending sort response: {}", response);
        }

        return ResponseEntity.ok(response);
    }
}
