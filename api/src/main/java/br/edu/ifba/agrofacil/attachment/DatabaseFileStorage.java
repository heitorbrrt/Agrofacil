// Armazenamento de anexos e documentos no PostgreSQL (tabela stored_file), para discos efêmeros.
package br.edu.ifba.agrofacil.attachment;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.NoSuchFileException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.storage.type", havingValue = "database")
public class DatabaseFileStorage implements FileStorage {

  private final JdbcClient jdbc;

  public DatabaseFileStorage(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public void save(String key, byte[] content) {
    jdbc.sql(
            """
            insert into stored_file (storage_key, content, updated_at)
            values (:key, :content, now())
            on conflict (storage_key)
            do update set content = excluded.content, updated_at = now()
            """)
        .param("key", key)
        .param("content", content)
        .update();
  }

  @Override
  public InputStream open(String key) {
    byte[] bytes =
        jdbc.sql("select content from stored_file where storage_key = :key")
            .param("key", key)
            .query(byte[].class)
            .optional()
            .orElseThrow(() -> new UncheckedIOException(new NoSuchFileException(key)));
    return new ByteArrayInputStream(bytes);
  }

  @Override
  public void delete(String key) {
    jdbc.sql("delete from stored_file where storage_key = :key").param("key", key).update();
  }
}
