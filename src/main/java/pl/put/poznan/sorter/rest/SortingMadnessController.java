package pl.put.poznan.sorter.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import pl.put.poznan.sorter.dto.SortRequest;
import pl.put.poznan.sorter.dto.SortResponse;
import pl.put.poznan.sorter.service.SortService;


@RestController
@RequestMapping("/sort")
public class SortingMadnessController {

    private static final Logger logger = LoggerFactory.getLogger(SortingMadnessController.class);

    private final SortService sortService;

    @Autowired
    public SortingMadnessController(SortService sortService) {
        this.sortService = sortService;
    }

    @RequestMapping(method = RequestMethod.POST, produces = "application/json")
    public ResponseEntity<SortResponse> sort(@RequestBody SortRequest request) {
        // TODO: Validate Request body and return proper errors.
        if (logger.isDebugEnabled()) {
            logger.debug("Received sort request: {}", request);
        }

        try {
            return ResponseEntity.ok(sortService.sort(request));
        } catch (Exception e) {
            logger.error(e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
