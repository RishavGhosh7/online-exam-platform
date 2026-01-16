package com.exam.platform.controller;

import com.exam.platform.dto.ApiResponse;
import com.exam.platform.model.Result;
import com.exam.platform.service.ResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    @Autowired
    private ResultService resultService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Result>>> getMyResults() {
        List<Result> results = resultService.getCurrentUserResults();
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Result>> getResultById(@PathVariable Long id) {
        Result result = resultService.getResultById(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
