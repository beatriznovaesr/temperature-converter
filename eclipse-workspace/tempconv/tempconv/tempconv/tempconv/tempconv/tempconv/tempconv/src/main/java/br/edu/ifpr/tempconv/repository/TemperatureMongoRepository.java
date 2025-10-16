package br.edu.ifpr.tempconv.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;

import br.edu.ifpr.tempconv.model.Temperature;
import br.edu.ifpr.tempconv.model.types.TemperatureTypes;
import br.edu.ifpr.tempconv.utils.TemperatureConverter;

public enum TemperatureMongoRepository {
   INSTANCE;

   private final String MONGODB_CONN = "mongodb://localhost:27017";
   private final String TEMP_DB      = "temperaturesdb";
   private final String TEMP_COLL    = "temperatures";

   private MongoClient               mongoClient;
   private MongoDatabase             database;
   private MongoCollection<Document> coll;

   TemperatureMongoRepository() {
      mongoClient = MongoClients.create(MONGODB_CONN);
      database    = mongoClient.getDatabase(TEMP_DB);
      coll        = database.getCollection(TEMP_COLL);
      System.out.println("Conectado ao DB e coleção");
   }
   
   public void populate() {
	   long deleted = coll.countDocuments();
	      if (deleted > 0L)
	         coll.drop();
	      
	   Temperature temp1 = new Temperature();
		 temp1.setTempi(27.3);
		 temp1.setTypei(TemperatureTypes.CELSIUS);
		 temp1.setTypeo(TemperatureTypes.FAHRENHEIT);
		 
		 Double tempo = TemperatureConverter.calculateTempOutput(temp1.getTypei(), temp1.getTempi(), temp1.getTypeo());
		 
		 temp1.setTempo(tempo);

		// garante que exista timestamp
		temp1.setTimestamp(LocalDateTime.now()); 
		insert(temp1);
		
	 Temperature temp2 = new Temperature();
		temp2.setTempi(37.3);
		temp2.setTypei(TemperatureTypes.CELSIUS);
		temp2.setTypeo(TemperatureTypes.FAHRENHEIT);
		 
		 Double tempo2 = TemperatureConverter.calculateTempOutput(temp2.getTypei(), temp2.getTempi(), temp2.getTypeo());
		 
		 temp2.setTempo(tempo2);

		// garante que exista timestamp
		temp2.setTimestamp(LocalDateTime.now()); 
		insert(temp2);
		
		Temperature temp3 = new Temperature();
		temp3.setTempi(37.3);
		temp3.setTypei(TemperatureTypes.CELSIUS);
		temp3.setTypeo(TemperatureTypes.FAHRENHEIT);
		 
		 Double tempo3 = TemperatureConverter.calculateTempOutput(temp3.getTypei(), temp3.getTempi(), temp3.getTypeo());
		 
		 temp3.setTempo(tempo3);

		// garante que exista timestamp
		temp3.setTimestamp(LocalDateTime.now()); 
		insert(temp3);
		
		Temperature temp4 = new Temperature();
		temp4.setTempi(37.3);
		temp4.setTypei(TemperatureTypes.KELVIN);
		temp4.setTypeo(TemperatureTypes.FAHRENHEIT);
		 
		 Double tempo4 = TemperatureConverter.calculateTempOutput(temp4.getTypei(), temp4.getTempi(), temp4.getTypeo());
		 
		 temp4.setTempo(tempo4);

		// garante que exista timestamp
		temp4.setTimestamp(LocalDateTime.now()); 
		insert(temp4);
		
		Temperature temp5 = new Temperature();
		temp5.setTempi(137.3);
		temp5.setTypei(TemperatureTypes.KELVIN);
		temp5.setTypeo(TemperatureTypes.FAHRENHEIT);
		 
		 Double tempo5 = TemperatureConverter.calculateTempOutput(temp5.getTypei(), temp5.getTempi(), temp5.getTypeo());
		 
		 temp5.setTempo(tempo5);

		// garante que exista timestamp
		temp4.setTimestamp(LocalDateTime.now()); 
		insert(temp4);
		
   }

   public boolean insert(Temperature temp) {
      Document doc = new Document("millis", temp.getMillis())
                         .append("tempi", temp.getTempi())
                         .append("typei", temp.getTypei().toString())
                         .append("tempo", temp.getTempo())
                         .append("typeo", temp.getTypeo().toString())
                         .append("timestamp", temp.getTimestamp().toString());
      
      return coll.insertOne(doc).getInsertedId() != null;
   }

   public boolean update(Temperature temp) {
      Bson filter = Filters.eq("millis", temp.getMillis());
      Bson update = Updates.combine(
            Updates.set("tempi", temp.getTempi()),
            Updates.set("typei", temp.getTypei().toString()),
            Updates.set("tempo", temp.getTempo()),
            Updates.set("typeo", temp.getTypeo().toString()),
            Updates.set("timestamp", temp.getTimestamp().toString())
      );

      return coll.updateOne(filter, update).getModifiedCount() > 0L;
   }

   public boolean delete(Temperature temp) {
      return delete(temp.getMillis());
   }

   public boolean delete(Long millis) {
      Bson filter = Filters.eq("millis", millis);
      return coll.deleteOne(filter).getDeletedCount() > 0L;
   }

   public int delete() {
      long deleted = coll.countDocuments();
      if (deleted > 0L)
         coll.drop();
      return (int) deleted;
   }

   public List<Temperature> findAll() {
      List<Temperature> temps = new ArrayList<>();
      FindIterable<Document> docs = coll.find();

      for (Document doc : docs)
         temps.add(docToTemperature(doc));

      return temps;
   }

   public Temperature findTemperature(Long millis) {
      if (millis == null) return null;

      Bson filter = Filters.eq("millis", millis);
      Document doc = coll.find(filter).first();

      if (doc == null) return null;
      return docToTemperature(doc);
   }

   public List<Temperature> findByTemperatureInput(TemperatureTypes typei) {
      Bson filter = Filters.eq("typei", typei.toString());
      List<Temperature> temps = new ArrayList<>();
      FindIterable<Document> docs = coll.find(filter);

      for (Document doc : docs)
         temps.add(docToTemperature(doc));

      return temps;
   }

   public List<Temperature> findByTemperatureOutput(TemperatureTypes typeo) {
      Bson filter = Filters.eq("typeo", typeo.toString());
      List<Temperature> temps = new ArrayList<>();
      FindIterable<Document> docs = coll.find(filter);

      for (Document doc : docs)
         temps.add(docToTemperature(doc));

      return temps;
   }

   public List<Temperature> findByTempi(Double tempi) {
      Bson filter = Filters.eq("tempi", tempi);
      List<Temperature> temps = new ArrayList<>();
      FindIterable<Document> docs = coll.find(filter);

      for (Document doc : docs)
         temps.add(docToTemperature(doc));

      return temps;
   }

   public List<Temperature> findByTempo(Double tempo) {
      Bson filter = Filters.eq("tempo", tempo);
      List<Temperature> temps = new ArrayList<>();
      FindIterable<Document> docs = coll.find(filter);

      for (Document doc : docs)
         temps.add(docToTemperature(doc));

      return temps;
   }
   
   private Temperature docToTemperature(Document doc) {
	    Temperature t = new Temperature(); // Usa o construtor padrão
	    t.setMillis(doc.getLong("millis")); // <-- AQUI ESTÁ A CORREÇÃO
	    t.setTempi(doc.getDouble("tempi"));
	    t.setTypei(TemperatureTypes.valueOf(doc.getString("typei")));
	    t.setTempo(doc.getDouble("tempo"));
	    t.setTypeo(TemperatureTypes.valueOf(doc.getString("typeo")));


	    return t;
	}
}
