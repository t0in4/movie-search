search based on the distance between vectors.  
Movie information such as the title,  
the director, and the plot, together with the embedding vector calculated from the
plot in a table.  
Then a user could get a list of movies with plots similar to the one
entered in the search text box.  
We’ll implement this example by using the following elements:
• LangChain4j for creating the embeddings and Quarkus to simplify the develop‐
ment and run the example.
• The sentence-transformers/paraphrase-MiniLM-L6-v2 model that maps sen‐
tences and paragraphs to a 384-dimensional dense vector space is especially used
for tasks like clustering or semantic search.
• PostgreSQL and the pgvector extension to provide vector support in the Post‐
greSQL database.
How to launch  
curl -X 'GET' 'http://localhost:8080/movies/api/search?q=thief%20who%20%20steals%20corporate' -H 'accept: application/json'  