package wordle.game;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;


public class WordleDictionary {

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4);

    /**
     * Shuts down the WordleDictionary executor service.
     */
    public static void shutdown() {
        EXECUTOR.shutdown(); // Stop accepting new tasks
        try {
            if (!EXECUTOR.awaitTermination(60, TimeUnit.SECONDS)) {
                EXECUTOR.shutdownNow(); // Force shutdown if tasks are taking too long
            }
        } catch (InterruptedException e) {
            EXECUTOR.shutdownNow();
            Thread.currentThread().interrupt(); // Preserve interruption status
        }
    }

    /**
     * This method fetches the definition of a word from the dictionary API.
     * @param word the word to fetch the definition for
     * @return the definition of the word
     */
    public static CompletableFuture<String> fetchDefinition(String word) {
        return CompletableFuture.supplyAsync(() -> {
            // initializing a string
            String def = "";
            // initializing a try catch statement
            try (HttpClient client = HttpClient.newHttpClient()){

                // entering the string and the word
                String url = "https://api.dictionaryapi.dev/api/v2/entries/en/" + word;

                // creating the request
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .build();

                // sending out a request and getting the response as a string
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                // retrieving the JSON string from the response
                String jsonResponse = response.body();

                // creating a object mapper instance
                ObjectMapper objectMapper = new ObjectMapper();

                // deserializing the ObjectMapper instance
                List<DictionaryEntry> dictionaryEntries = objectMapper.readValue(jsonResponse,
                        objectMapper.getTypeFactory().constructCollectionType(List.class, DictionaryEntry.class));

                if(!dictionaryEntries.isEmpty()) {
                    DictionaryEntry entry = dictionaryEntries.get(0);

                    Meaning meaning = entry.meanings.get(0);
                    Definition definition = meaning.definitions.get(0);

                    def = definition.definition;

                }

            } catch (IOException | InterruptedException exception) {
                System.out.println(exception.getMessage());
                def = "No Definition Available!";
            }
            return def;
        }, EXECUTOR);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class DictionaryEntry {
        public String word;
        public List<Meaning> meanings;
    }

    private static class Meaning {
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
    private static class Definition {
        public String definition;
        public String example;
    }
}
