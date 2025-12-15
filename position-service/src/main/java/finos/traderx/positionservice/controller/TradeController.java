package finos.traderx.positionservice.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import finos.traderx.positionservice.model.Trade;
import finos.traderx.positionservice.service.TradeService;

@CrossOrigin("*")
@RestController
@RequestMapping(value="/trades", produces="application/json")
public class TradeController {

	private static final Logger log = LoggerFactory.getLogger(TradeController.class);

	@Autowired
	TradeService tradeService;
 

	@GetMapping("/{accountId}")
	public ResponseEntity<List<Trade>> getByAccountId(@PathVariable int accountId) {
		log.info("Fetching trades for account {}", accountId);
		List<Trade> retVal = this.tradeService.getTradesByAccountID(accountId);
		log.info("Found {} trades for account {}", retVal.size(), accountId);
		return ResponseEntity.ok(retVal);
	}

	@GetMapping("/")
	public ResponseEntity<List<Trade>> getAllTrades() {
		log.info("Fetching all trades");
		List<Trade> trades = this.tradeService.getAllTrades();
		log.info("Found {} total trades", trades.size());
		return ResponseEntity.ok(trades);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> generalError(Exception e) {
		log.error("Error processing request: {}", e.getMessage(), e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
	}
}
