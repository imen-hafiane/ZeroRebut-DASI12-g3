package tn.esprit.zerorebut.stock.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.zerorebut.stock.dto.ArticleStockResponseDTO;
import tn.esprit.zerorebut.stock.service.IStockService;

@RestController
@RequestMapping("/api/lots")
@RequiredArgsConstructor
public class LotController {

    private final IStockService stockService;

    @PutMapping("/{id}/bloquer")
    public ArticleStockResponseDTO bloquer(@PathVariable Long id) {
        return stockService.bloquerLot(id);
    }
}