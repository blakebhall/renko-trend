package com.rabbitholecapital.renkotrend.service;

import com.rabbitholecapital.renkotrend.manager.SecurityManager;
import com.rabbitholecapital.renkotrend.model.*;
import com.rabbitholecapital.renkotrend.model.dto.HistoricalCandleDTO;
import com.rabbitholecapital.renkotrend.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;
import java.util.Set;

@Slf4j
@Service
public class StrategyService {

    public final Set<CandleType> SHORT_TRADE_PRICE_ACTION_CANDLES = Set.of(CandleType.BEARISH, CandleType.BEARISH_SHOOTING_STAR);
    public final Set<CandleType> LONG_TRADE_PRICE_ACTION_CANDLES = Set.of(CandleType.BULLISH, CandleType.BULLISH_HAMMER);

    public StrategyService() {
    }

    public void evaluate(HistoricalCandleDTO historicalCandleDTO) {
        Security security = SecurityManager.getInstance().getSecurities().get(historicalCandleDTO.getSymbol());
        ZonedDateTime startOfTradingDay = DateUtil.getMarketOpenDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(13).withMinute(30));
        ZonedDateTime endOfTradingDay = DateUtil.getTradeDetectionCutoffDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(19).withMinute(50));


        if(historicalCandleDTO.getHd().getTSEventParsed().isAfter(startOfTradingDay) && security.getCandleMap().get(TimeFrame.ONE_MIN).size() > 5) {
            setFiveMinCandle(startOfTradingDay, security, historicalCandleDTO);
        }

        if(historicalCandleDTO.getHd().getTSEventParsed().isAfter(startOfTradingDay) && security.getCandleMap().get(TimeFrame.ONE_MIN).size() > 15) {
            setFifteenMinCandle(startOfTradingDay, security, historicalCandleDTO);
            //detect the candle pattern A, B, C
            if(historicalCandleDTO.getHd().getTSEventParsed().isAfter(startOfTradingDay.plusMinutes(4)) && historicalCandleDTO.getHd().getTSEventParsed().isBefore(endOfTradingDay)) {
                detectThreeCandlePattern(startOfTradingDay, security, historicalCandleDTO);
            }

            checkOneCandleGap(security);
//            checkIfPriceActionOccurred(security);
//            checkIfRetestOccurred(security);
//            checkIfClosedInsideOpeningFiveChannel(security);
            calculateEstimatedStoppLoss(security);
//            checkForReverseEntry(security, startOfTradingDay, TimeFrame.FIVE_MIN);

        }
    }

    private void checkForReverseEntry(Security security, ZonedDateTime startOfTradingDay, TimeFrame timeFrame) {
        if(security.getTrade() != null) {
            if((security.getTrade().getTradeStatus() == TradeStatus.DETECTED || security.getTrade().getTradeStatus() == TradeStatus.PENDING_OPEN) && !security.getTrade().isInverted()) {
                Candle currentCandle = security.getCandleMap().get(timeFrame).getFirst();
                if((currentCandle.getCandleId() == security.getTrade().getCandleC().getCandleId()
                        || currentCandle.getCandleId() == security.getTrade().getCandleC().getCandleId() + 1
                        || currentCandle.getCandleId() == security.getTrade().getCandleC().getCandleId() + 2
                        || currentCandle.getCandleId() == security.getTrade().getCandleC().getCandleId() + 3
                )
                        && currentCandle.getTicks() < 2
                ) {
                    if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                        if(security.getTrade().getCandleC().getPriceAction() == CandleType.BEARISH_HANGING_MAN
                                || isNextCandleEngulfing(security, timeFrame)
                        ) {
                            log.atInfo().log("Reverse Entry Detected for " + security.getSymbol() + " at " + security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen());
                            security.getTrade().setTradeDirection(TradeDirection.LONG);
                            security.getTrade().setOpenPrice(security.getCandleMap().get(timeFrame).getFirst().getClose());
                            security.getTrade().setTargetPrice(security.getStatisticsMap().get(startOfTradingDay).getFifteenMinHigh());
                            security.getTrade().setStopLossPrice(security.getTrade().getCandleC().getLow());
                            security.getTrade().setInverted(true);
                            log.atInfo().log("Changing to Long with an Open Price of " + security.getTrade().getOpenPrice()
                                    + " Target Price of " + security.getTrade().getTargetPrice()
                                    + " Stop Loss Price of " + security.getTrade().getStopLossPrice()
                            );

                        }
                    } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                        if(security.getTrade().getCandleC().getPriceAction() == CandleType.BULLISH_INVERTED_HAMMER
                                || isNextCandleEngulfing(security, timeFrame)
                        ) {
                            log.atInfo().log("Reverse Entry Detected for " + security.getSymbol() + " at " + security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen());
                            security.getTrade().setTradeDirection(TradeDirection.SHORT);
                            security.getTrade().setOpenPrice(security.getCandleMap().get(timeFrame).getFirst().getClose());
                            security.getTrade().setTargetPrice(security.getStatisticsMap().get(startOfTradingDay).getFifteenMinLow());
                            security.getTrade().setStopLossPrice(security.getTrade().getCandleC().getHigh());
                            security.getTrade().setInverted(true);
                            log.atInfo().log("Changing to Short with an Open Price of " + security.getTrade().getOpenPrice()
                                    + " Target Price of " + security.getTrade().getTargetPrice()
                                    + " Stop Loss Price of " + security.getTrade().getStopLossPrice()
                            );
                        }
                    }
                }
            }
        }
    }

    private boolean isNextCandleEngulfing(Security security, TimeFrame timeFrame) {
        if(security.getCandleMap().get(timeFrame).size() < 3) {
            return false;
        }
        Candle firstCandle = security.getCandleMap().get(timeFrame).get(2);
        Candle secondCandle = security.getCandleMap().get(timeFrame).get(1);
        if(secondCandle.getBodyHigh() >= firstCandle.getBodyHigh()
            && secondCandle.getBodyLow() <= (firstCandle.getBodyLow() + 0.25)
            ) {
            return true;
        }
        return false;
    }

    private void calculateEstimatedStoppLoss(Security security) {
        if(security.getTrade() != null) {
            Candle candle = security.getTrade().getCandleA();
            if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                if(security.getTrade().getEstimatedStopLossPrice() == null) {
                    security.getTrade().setEstimatedStopLossPrice(candle.getHigh());
                } else if(security.getTrade().getEstimatedStopLossPrice() < candle.getHigh()) {
                    security.getTrade().setEstimatedStopLossPrice(candle.getHigh());
                }
            } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                if(security.getTrade().getEstimatedStopLossPrice() == null) {
                    security.getTrade().setEstimatedStopLossPrice(candle.getLow());
                } else if(security.getTrade().getEstimatedStopLossPrice() > candle.getLow()) {
                    security.getTrade().setEstimatedStopLossPrice(candle.getLow());
                }
            }
        }
    }

    private void detectThreeCandlePattern(ZonedDateTime startOfTradingDay, Security security, HistoricalCandleDTO historicalCandleDTO) {
        if(security.getCandleMap().get(TimeFrame.FIVE_MIN).getFirst().getTicks() > 1) {
            return;
        }

        if(security.getCandleMap().get(TimeFrame.FIVE_MIN).size() > 3 && security.getStatisticsMap().get(startOfTradingDay).getFifteenMinHigh() != null) {
            Candle candleA = security.getCandleMap().get(TimeFrame.FIVE_MIN).get(3);
            Candle candleB = security.getCandleMap().get(TimeFrame.FIVE_MIN).get(2);
            Candle candleC = security.getCandleMap().get(TimeFrame.FIVE_MIN).get(1);
            Candle detectionCandle = security.getCandleMap().get(TimeFrame.FIVE_MIN).get(0);
            Double fifteenMinHigh = security.getStatisticsMap().get(startOfTradingDay).getFifteenMinHigh();
            Double fifteenMinLow = security.getStatisticsMap().get(startOfTradingDay).getFifteenMinLow();

            //detect a short pattern
            if(((candleA.getClose() > fifteenMinLow && (candleB.getClose() < fifteenMinLow || candleC.getClose() < fifteenMinLow))
                    || (candleA.getHigh() > fifteenMinLow && candleA.getClose() < fifteenMinLow && candleB.getClose() < fifteenMinLow && candleC.getClose() < fifteenMinLow))
                    && candleA.getLow() > candleC.getHigh() //this is the fair value gap
            ) {
                if(security.getTrade() == null) {
                    log.atInfo().log("Short Trade Pattern Detected for " + security.getSymbol() + " at " + historicalCandleDTO.getHd().getTSEventParsed());
                    Trade trade = new Trade();
                    trade.setTradeStatus(TradeStatus.DETECTED);
                    trade.setSymbol(security.getSymbol());
                    trade.setDetectionDate(historicalCandleDTO.getHd().getTSEventParsed());
                    trade.setTradeDirection(TradeDirection.SHORT);
                    trade.setCandleA(candleA);
                    trade.setCandleB(candleB);
                    trade.setCandleC(candleC);
                    trade.setDetectionCandle(detectionCandle);
                    trade.calculateGap();
                    security.setTrade(trade);
                } else {
                    log.atInfo().log("Blocked Short Trade Pattern Detected for " + security.getSymbol() + " at " + historicalCandleDTO.getHd().getTSEventParsed());
                }

            //detect a long pattern
            } else if(((candleA.getClose() < fifteenMinHigh && (candleB.getClose() > fifteenMinHigh || candleC.getClose() > fifteenMinHigh))
                    || (candleA.getLow() < fifteenMinHigh && candleA.getClose() > fifteenMinHigh && candleB.getClose() > fifteenMinHigh && candleC.getClose() > fifteenMinHigh))
                    && candleA.getHigh() < candleC.getLow() //this is the fair value gap
            ) {
                if(security.getTrade() == null) {
                    log.atInfo().log("Long Trade Pattern Detected for " + security.getSymbol() + " at " + historicalCandleDTO.getHd().getTSEventParsed());
                    Trade trade = new Trade();
                    trade.setTradeStatus(TradeStatus.DETECTED);
                    trade.setSymbol(security.getSymbol());
                    trade.setDetectionDate(historicalCandleDTO.getHd().getTSEventParsed());
                    trade.setTradeDirection(TradeDirection.LONG);
                    trade.setCandleA(candleA);
                    trade.setCandleB(candleB);
                    trade.setCandleC(candleC);
                    trade.setDetectionCandle(detectionCandle);
                    trade.calculateGap();
                    security.setTrade(trade);
                } else {
                    log.atInfo().log("Blocked Long Trade Pattern Detected for " + security.getSymbol() + " at " + historicalCandleDTO.getHd().getTSEventParsed());
                }
            }
        }
    }

    private void checkOneCandleGap(Security security) {
        if(security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.DETECTED) {
            if(security.getTrade().getGapHigh() < security.getTrade().getGapLow()) {
                log.atInfo().log("One Candle Gap High and Low Flipped for " + security.getSymbol() + " at " + security.getTrade().getDetectionDate());
                security.getTrade().setTradeStatus(TradeStatus.CANCELLED);
                security.getOldTrades().add(security.getTrade());
                security.setTrade(null);
            }
        }
    }

    private void checkIfClosedInsideOpeningFiveChannel(Security security) {
        //TODO: check to see if the candle closed above the opening level of the 5 min
        if(security.getTrade() != null && (security.getTrade().getTradeStatus() == TradeStatus.DETECTED || security.getTrade().getTradeStatus() == TradeStatus.RETESTED)) {
            Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst();
            ZonedDateTime startOfTradingDay = candle.getDateOpen().withHour(13).withMinute(30).withSecond(0).withNano(0);
            if(security.getTrade().getTradeDirection() == TradeDirection.LONG && candle.getClose() < security.getStatisticsMap().get(startOfTradingDay).getFiveMinHigh()) {
                log.atInfo().log("Trade Cancelled as Long Trade Closed Below Gap High for " + security.getSymbol() + " at " + candle.getDateOpen());
                security.getTrade().setTradeStatus(TradeStatus.CANCELLED);
                security.getOldTrades().add(security.getTrade());
                security.setTrade(null);
            } else if(security.getTrade().getTradeDirection() == TradeDirection.SHORT && candle.getClose() > security.getStatisticsMap().get(startOfTradingDay).getFiveMinLow()) {
                log.atInfo().log("Trade Cancelled as Short Trade Closed Above Gap Low for " + security.getSymbol() + " at " + candle.getDateOpen());
                security.getTrade().setTradeStatus(TradeStatus.CANCELLED);
                security.getOldTrades().add(security.getTrade());
                security.setTrade(null);
            }
        }
    }

    private void checkIfPriceActionOccurred(Security security) {
        if(security.getTrade() != null && security.getTrade().getTradeStatus() == TradeStatus.RETESTED) {
            Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).get(1);
            Candle retestCandle = security.getTrade().getRetestCandle();

            if(candle.getCandleId().equals(retestCandle.getCandleId())) {
                return;
            }

            if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                if(candle.getHigh() > retestCandle.getBodyHigh()
                        && candle.getLow() < retestCandle.getBodyLow()
                        && candle.getClose() < retestCandle.getClose()
//                        && candle.getClose() < security.getTrade().getGapHigh()
                ) {
                    security.getTrade().setTradeStatus(TradeStatus.PENDING_OPEN);
                    log.atInfo().log("Pending Short Trade Price Action Occurred for " + security.getSymbol() + " at " + candle.getDateOpen());
                }
            } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                if(candle.getLow() < retestCandle.getBodyLow()
                        && candle.getHigh() > retestCandle.getBodyHigh()
                        && candle.getClose() > retestCandle.getClose()
//                        && candle.getClose() > security.getTrade().getGapLow()
                ) {
                    security.getTrade().setTradeStatus(TradeStatus.PENDING_OPEN);
                    log.atInfo().log("Pending Long Trade Price Action Occurred for " + security.getSymbol() + " at " + candle.getDateOpen());
                }
            }
        }
    }

    private void checkIfRetestOccurred(Security security) {
        if(security.getTrade() != null && (security.getTrade().getTradeStatus() == TradeStatus.DETECTED || security.getTrade().getTradeStatus() == TradeStatus.RETESTED)) {
            Candle candle = security.getCandleMap().get(TimeFrame.ONE_MIN).get(1);

            if(candle.getCandleId().equals(security.getTrade().getCandleA().getCandleId())
                    || candle.getCandleId().equals(security.getTrade().getCandleB().getCandleId())
                    || candle.getCandleId().equals(security.getTrade().getCandleC().getCandleId())
            ) {
                return;
            }

            if(security.getTrade().getTradeDirection() == TradeDirection.SHORT) {
                if(candle.getHigh() >= security.getTrade().getGapLow()) {
                    security.getTrade().setTradeStatus(TradeStatus.RETESTED);
                    if(security.getTrade().getRetestCandle() == null) {
                        security.getTrade().setRetestCandle(candle);
                    } else if(security.getTrade().getRetestCandle().getHigh() < candle.getHigh()) {
                        security.getTrade().setRetestCandle(candle);
                    }
                    log.atInfo().log("Pending Short Trade Retest Occurred for " + security.getSymbol() + " at " + candle.getDateOpen());
                }
            } else if(security.getTrade().getTradeDirection() == TradeDirection.LONG) {
                if(candle.getLow() <= security.getTrade().getGapHigh()) {
                    security.getTrade().setTradeStatus(TradeStatus.RETESTED);
                    if(security.getTrade().getRetestCandle() == null) {
                        security.getTrade().setRetestCandle(candle);
                    } else if(security.getTrade().getRetestCandle().getLow() > candle.getLow()) {
                        security.getTrade().setRetestCandle(candle);
                    }
                    log.atInfo().log("Pending Long Trade Retest Occurred for " + security.getSymbol() + " at " + candle.getDateOpen());
                }
            }
        }
    }

    public void setFiveMinCandle(ZonedDateTime startOfTradingDay, Security security, HistoricalCandleDTO historicalCandleDTO) {
        ZonedDateTime endOfFiveMinCandle = DateUtil.getMarketOpenDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(13).withMinute(45)).plusMinutes(5);
        if(historicalCandleDTO.getHd().getTSEventParsed().isAfter(endOfFiveMinCandle) && security.getStatisticsMap().get(startOfTradingDay).getFiveMinLow() == null) {
            Candle candle = security.getCandleMap().get(TimeFrame.FIVE_MIN).get(1);
            security.getStatisticsMap().get(startOfTradingDay).setFiveMinLow(candle.getLow());
            security.getStatisticsMap().get(startOfTradingDay).setFiveMinHigh(candle.getHigh());
        }
    }

    public void setFifteenMinCandle(ZonedDateTime startOfTradingDay, Security security, HistoricalCandleDTO historicalCandleDTO) {
        ZonedDateTime endOfFifteenMinCandle = DateUtil.getMarketOpenDate(security.getCandleMap().get(TimeFrame.ONE_MIN).getFirst().getDateOpen().withHour(13).withMinute(45)).plusMinutes(15);
        if(historicalCandleDTO.getHd().getTSEventParsed().isAfter(endOfFifteenMinCandle) && security.getStatisticsMap().get(startOfTradingDay).getFifteenMinLow() == null) {
            Candle candle = security.getCandleMap().get(TimeFrame.FIFTEEN_MIN).get(1);
            security.getStatisticsMap().get(startOfTradingDay).setFifteenMinLow(candle.getLow());
            security.getStatisticsMap().get(startOfTradingDay).setFifteenMinHigh(candle.getHigh());
        }
    }

}
