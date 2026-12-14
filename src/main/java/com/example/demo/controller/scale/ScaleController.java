package com.example.demo.controller.scale;

import com.example.demo.request.ScaleConfigRequest;
import com.example.demo.service.scale.ScaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${api.prefix}/scale")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ScaleController {
    private final ScaleService scaleService;

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping
    public Long getWeight() {
        return scaleService.readWeight();
    }

    @PreAuthorize("hasAnyRole('ADMIN','SCALESETTINGS')")
    @PostMapping("/config")
    public String updateConfig(@RequestBody ScaleConfigRequest request) {
        scaleService.updateConfig(request);
        return "Scale configuration updated!";
    }
}
