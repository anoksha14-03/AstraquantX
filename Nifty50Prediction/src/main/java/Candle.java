public class Candle {
	 String date;
	 double open;
	 double high;
	 double low;
	 double close;
	 long volume;
	 double ema12;
	 double ema26;
	 double rsi;
	 double macd;
	 double signalLine;
	 double macdHistogram;

   // Constructor to initialize the candle data
 public Candle(String date, double open, double high, double low, double close, long volume) {
	  this.date = date;
      this.open = open;
	  this.high = high;
      this.low = low;
	  this.close = close;
	  this.volume = volume;
		    }
		}
