package com.company.hraccount.controller;

import com.company.hraccount.service.export.VacationDocumentExportService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static com.company.hraccount.service.export.VacationDocumentExportService.DOCX_MEDIA_TYPE;

@RestController
@RequestMapping("/rest/export/vacations")
public class VacationAcknowledgmentExportController {
    private final VacationDocumentExportService exportService;

    public VacationAcknowledgmentExportController(VacationDocumentExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/{vacationId}/acknowledgment")
    public ResponseEntity<byte[]> download(@PathVariable("vacationId") UUID vacationId) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(DOCX_MEDIA_TYPE))
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("Лист ознакомления с приказом.docx", StandardCharsets.UTF_8)
                                .build().toString())
                .body(exportService.exportAcknowledgment(vacationId));
    }
}
