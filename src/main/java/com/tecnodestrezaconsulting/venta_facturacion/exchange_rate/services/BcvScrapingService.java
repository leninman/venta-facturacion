package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.services;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.utils.SslUtil;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class BcvScrapingService {

    private static final String BCV_URL = "https://www.bcv.org.ve/";

    public List<ExchangeRateDTO> fetchExchangeRates() {

        List<ExchangeRateDTO> result = new ArrayList<>();

        try {

            /*Document doc = Jsoup.connect(BCV_URL)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .timeout(15000)
                    .followRedirects(true)
                    .get();*/

            SslUtil.disableSslVerification();

            Connection.Response response = Jsoup.connect("https://www.bcv.org.ve/")
                    .userAgent("Mozilla/5.0")
                    .timeout(15000)
                    .followRedirects(true)
                    .execute();

            log.info("STATUS CODE: {}", response.statusCode());
            log.info("CONTENT TYPE: {}", response.contentType());
            log.info("BODY LENGTH: {}", response.body().length());

            Document doc = response.parse();

            log.info("BCV HTML length: {}", doc.html().length());

            for (CurrencyCode currency : CurrencyCode.values()) {

                BigDecimal rate = extractRate(doc, currency);

                if (rate != null) {

                    result.add(
                            ExchangeRateDTO.builder()
                                    .currencyCode(currency)
                                    .rate(rate)
                                    .build()
                    );

                    log.info("{} => {}", currency, rate);

                } else {
                    log.warn("No se pudo extraer: {}", currency);
                }
            }

            return result;

        /*} catch (IOException e) {

            log.error("Error conectando al BCV", e);

            throw new RuntimeException("Error fetching BCV rates");
        }*/
        }catch (IOException e) {

                log.error("ERROR REAL BCV SCRAPING", e);

                throw new RuntimeException(
                        "Error fetching BCV rates: " + e.getMessage()
                );
            }
    }

    /**
     * Estrategia:
     * 1. Buscar contenedores típicos del BCV
     * 2. Buscar texto dentro de bloques
     * 3. fallback simple si cambia estructura
     */
    private BigDecimal extractRate(Document doc, CurrencyCode currency) {

        try {

            // 1. Intento por id típico (BCV suele usar ids por moneda)
            String id = mapCurrencyToId(currency);

            if (id != null) {

                Element element = doc.getElementById(id);

                if (element != null) {

                    String value = element.text();
                    return parseNumber(value);
                }
            }

            // 2. fallback: buscar por texto cercano
            Element fallback = doc.selectFirst("div:contains(" + currency.name() + ")");

            if (fallback != null) {

                String text = fallback.text();
                return parseNumber(text);
            }

        } catch (Exception e) {

            log.error("Error parsing {}", currency, e);
        }

        return null;
    }

    /**
     * BCV suele usar IDs fijos como:
     * div dolar / euro etc (puede variar)
     */
    private String mapCurrencyToId(CurrencyCode currency) {

        return switch (currency) {

            case USD -> "dolar";
            case EUR -> "euro";
            case CNY -> "yuan";
            case TRY -> "lira";
            case RUB -> "rublo";
            case VES -> "Bolívar venezolano";
        };
    }

    /**
     * Extrae el primer número válido tipo:
     * 508,60 o 508.60
     */
    private BigDecimal parseNumber(String text) {

        if (text == null) return null;

        String cleaned = text
                .replaceAll("[^0-9,\\.]", "")
                .trim();

        if (cleaned.isEmpty()) return null;

        // normalizar formato latino
        cleaned = cleaned.replace(".", "").replace(",", ".");

        try {
            return new BigDecimal(cleaned);
        } catch (Exception e) {
            log.error("No se pudo parsear número: {}", text);
            return null;
        }
    }


}