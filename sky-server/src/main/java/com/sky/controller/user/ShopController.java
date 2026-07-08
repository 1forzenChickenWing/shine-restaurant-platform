package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.ShopStatusService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RequestMapping("/user/shop")
@RestController("userShopController")
@RequiredArgsConstructor
@Api(tags = "User shop")
public class ShopController {

    private final ShopStatusService shopStatusService;

    @GetMapping("/status")
    @ApiOperation("Query shop status")
    public Result<Integer> queryStatus() {
        log.info("Query shop status");
        return Result.success(shopStatusService.queryStatus());
    }
}
