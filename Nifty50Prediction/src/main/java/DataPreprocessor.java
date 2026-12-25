import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DataPreprocessor {

    public static List<Candle> preprocess(List<Candle> marketData) {

        // Format of dates in our CSV: 12-Nov-26
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd-MMM-yy", Locale.ENGLISH);

        Set<String> dates = new HashSet<>();

        Iterator<Candle> iterator = marketData.iterator();

        while (iterator.hasNext()) {

            Candle candle = iterator.next();

            // Check invalid price and volume values
            boolean invalid =
                    candle.open <= 0 ||
                    candle.high <= 0 ||
                    candle.low <= 0 ||
                    candle.close <= 0 ||
                    candle.volume < 0 ||
                    candle.high < candle.open ||
                    candle.high < candle.close ||
                    candle.high < candle.low ||
                    candle.low > candle.open ||
                    candle.low > candle.close;
                    System.out.println("Hi");
            // Check duplicate dates
            if (invalid || !dates.add(candle.date)) {
                iterator.remove();
            }
        }

        // Sort dates from oldest to newest
        marketData.sort((c1, c2) ->
                LocalDate.parse(c1.date, formatter)
                .compareTo(LocalDate.parse(c2.date, formatter))
        );

        return marketData;
        
        
    }
}
