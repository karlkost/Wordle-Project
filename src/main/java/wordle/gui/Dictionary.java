package wordle.gui;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;


public class Dictionary {

    /**
     * method for fetching a definition
     * @param word word to be looked for
     * @return the definition
     */
    @SuppressWarnings("CallToPrintStackTrace")
    public String fetchDefinition(String word) {

        // initializing a string
        String returnDefinition = "";
        
        // initializing a try catch statement
        try {

            // entering the string and the word
            String url = "https://api.dictionaryapi.dev/api/v2/entries/en/" + word;


            // creating the client and request
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

            // sending out a request and getting the response as a string
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // retrieving the JSON string from the response
            String jsonResponse = response.body();
            System.out.println(jsonResponse);

            // creating a object mapper instance
            ObjectMapper objectMapper = new ObjectMapper();

            // deserializing the ObjectMapper instance
            List<DictionaryEntry> dictionaryEntries = objectMapper.readValue(jsonResponse,
            objectMapper.getTypeFactory().constructCollectionType(List.class, DictionaryEntry.class));

            if(!dictionaryEntries.isEmpty()) {
                DictionaryEntry entry = dictionaryEntries.get(0);
                System.out.println("Word: " + entry.word);

                Meaning meaning = entry.meanings.get(0);
                Definition definition = meaning.definitions.get(0);

                returnDefinition = definition.definition;

            }
            
        } catch (IOException | InterruptedException exception) {
            exception.printStackTrace();
        }

        // returning the definition
        return returnDefinition;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DictionaryEntry {
        public String word;
        public List<Meaning> meanings;
    }

    public static class Meaning {
        public String partOfSpeech;
        public List<Definition> definitions;

        private List<String> synonyms;
        private List<String> antonyms;

        public String getPartOfSpeech() { 
            return partOfSpeech; 
        }

        public void setPartOfSpeech(String partOfSpeech) { 
            this.partOfSpeech = partOfSpeech; 
        }
    
        public List<Definition> getDefinitions() { 
            return definitions; 
        }

        public void setDefinitions(List<Definition> definitions) {
            this.definitions = definitions; 
        }
    
        public List<String> getSynonyms() {
            return synonyms; 
        }

        public void setSynonyms(List<String> synonyms) {
            this.synonyms = synonyms; 
        }
    
        public List<String> getAntonyms() { 
            return antonyms; 
        }

        public void setAntonyms(List<String> antonyms) {
             this.antonyms = antonyms; 
        }

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Definition {
        public String definition;
        public String example;
    }



}
