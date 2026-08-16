package com.bank.customer.controller;

import com.bank.customer.service.CatalogService;
import io.reactivex.rxjava3.core.Single;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.adapter.rxjava.RxJava3Adapter;

import java.util.List;

/**
 * Master data catalog endpoints backed by Redis.
 */
@RestController
@RequestMapping("/api/v1/catalogs")
@RequiredArgsConstructor
@Tag(name = "Catalogs", description = "Master data catalogs")
public class CatalogController {

    private final CatalogService catalogService;

    /**
     * Lists identification document types.
     *
     * @return document types
     */
    @GetMapping("/document-types")
    @Operation(summary = "List document types")
    public Single<List<String>> documentTypes() {
        return RxJava3Adapter.monoToSingle(catalogService.documentTypes());
    }
}
