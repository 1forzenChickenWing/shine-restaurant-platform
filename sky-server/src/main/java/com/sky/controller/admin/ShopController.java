package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.ShopStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/admin/shop")
@RestController
@RequiredArgsConstructor
@Api(tags = "Admin shop")
public class ShopController {

    private final ShopStatusService shopStatusService;

    @PutMapping("/{status}")
    @ApiOperation("Set shop status")
    public Result<Void> setStatus(@PathVariable Integer status) {
        log.info("Set shop status: {}", status);
        shopStatusService.setStatus(status);
        return Result.success();
    }

    @GetMapping("/status")
    @ApiOperation("Query shop status")
    public Result<Integer> queryStatus() {
        log.info("Query shop status");
        return Result.success(shopStatusService.queryStatus());
    }
}
