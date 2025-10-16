package br.edu.ifpr.tempconv.model;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import br.edu.ifpr.tempconv.model.types.TemperatureTypes;
import jakarta.validation.constraints.Pattern;
import jakarta.ws.rs.FormParam;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import br.edu.ifpr.tempconv.restful.LocalDateTimeAdapter;
import br.edu.ifpr.tempconv.utils.TemperatureUtils;

@XmlRootElement
@XmlType(propOrder= {"timestamp", "typei", "tempi", "typeo", "tempo"})
@XmlAccessorType(XmlAccessType.FIELD)
public class Temperature {
	@JsonFormat(shape=JsonFormat.Shape.STRING, 
				pattern="yyyy-MM-dd@HH:mm:ss"/*,
                locale="pt_BR"*/)
	
	@XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
   private LocalDateTime    timestamp;
   private Long             millis;

   @JsonProperty("temperatura_entrada")
   @XmlElement(name= "temp_entrada")
   @Pattern(regexp= "[-+]?\\d*([.,]\\d+)?", message= "Temperatura inválida")
   @FormParam("tempi") 
   private Double           tempi;
   
   @JsonProperty("tipo_temperatura_entrada")
   @XmlElement(name= "tipo_temp_entrada")
   @FormParam("typei") 
   private TemperatureTypes typei;
   
   @JsonProperty("temperatura_saida")
   @XmlElement(name= "temp_saida")
   @FormParam("tempo") 
   private Double           tempo;
   
   @JsonProperty("tipo_temperatura_saida")
   @XmlElement(name= "tipo_temp_saida")
   @FormParam("typeo") 
   private TemperatureTypes typeo;

   public Temperature() {
	   this.timestamp = LocalDateTime.now();
	   this.millis    = TemperatureUtils.timestampToMillis(this.timestamp);
   }
   
   public Temperature(Double tempi, TemperatureTypes typei,
                      Double tempo, TemperatureTypes typeo) {
      this.timestamp = LocalDateTime.now();
      this.millis    = TemperatureUtils.timestampToMillis(this.timestamp);
      this.tempi     = tempi;
      this.typei     = typei;
      this.tempo     = tempo;
      this.typeo     = typeo;
   }

   public void setTimestamp(LocalDateTime timestamp) {
      this.timestamp = timestamp;
   }
   public LocalDateTime getTimestamp() { return timestamp; }
   public Long getMillis() { return this.millis; }

   public void setTempi(Double tempi) { this.tempi = tempi; }
   public Double getTempi() { return tempi; }

   public void setTypei(TemperatureTypes typei) { this.typei = typei; }
   public TemperatureTypes getTypei() { return typei; }

   public void setTempo(Double tempo) { this.tempo = tempo; }
   public Double getTempo() { return tempo; }

   public void setTypeo(TemperatureTypes typeo) { this.typeo = typeo; }
   public TemperatureTypes getTypeo() { return typeo; }
   
   public void setMillis(Long millis) { this.millis = millis; }
   
   
   @Override
   public String toString() {
      // formatar data e hora
      DateTimeFormatter dtf = DateTimeFormatter.ofLocalizedDateTime(
                                                             FormatStyle.LONG,
                                                             FormatStyle.SHORT);
      // formatar números de ponto flutuante
      NumberFormat      nf  = NumberFormat.getInstance();
      StringBuffer      sb  = new StringBuffer();

      nf.setMaximumFractionDigits(2);

      sb.append("Temperature [").append("\n")
        .append("timestamp=").append(timestamp.format(dtf)).append("\n")
        .append("millis=").append(millis).append("\n")
        .append("temp input=").append(nf.format(tempi == null ? 0 : tempi))
                              .append(" (")
                              .append(typei.description())
                              .append(" ")
                              .append(typei.symbol())
                              .append(")")
        .append("\n")
        .append("temp ouput=").append(nf.format(tempo == null ? 0 : tempo))
                              .append(" (").append(typeo.description())
                              .append(" ")
                              .append(typeo.symbol())
                              .append(")")
        .append("\n")
        .append("]");

      return sb.toString();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) return true;
      if (obj == null) return false;
      if (getClass() != obj.getClass()) return false;

      Temperature other = (Temperature) obj;

      return Objects.equals(tempi,other.tempi) &&
             Objects.equals(tempo,other.tempo) &&
             Objects.equals(timestamp,other.timestamp) &&
             typei == other.typei && typeo == other.typeo;
   }

   @Override
   public int hashCode() {
      return Objects.hash(tempi, tempo, timestamp, typei, typeo);
   }

  
}
