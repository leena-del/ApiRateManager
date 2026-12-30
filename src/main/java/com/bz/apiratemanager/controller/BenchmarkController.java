package com.bz.apiratemanager.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bz.apiratemanager.benchmark.BenchmarkResult;
import com.bz.apiratemanager.benchmark.BenchmarkService;

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @GetMapping("/compare")
    public List<BenchmarkResult> compareAlgorithms(
            @RequestParam(defaultValue = "5") int limit,
            @RequestParam(defaultValue = "10000") long windowSize,
            @RequestParam(defaultValue = "10000") int totalRequests) {

        return benchmarkService.compareAlgorithms(
                limit, windowSize, totalRequests);
    }
}