package me.scpark.springdeveloper.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import me.scpark.springdeveloper.dao.Article;
import me.scpark.springdeveloper.dto.ArticleCreationRequest;
import me.scpark.springdeveloper.dto.UpdateArticleRequest;
import me.scpark.springdeveloper.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BlogApiControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper; // 객체 -> JSON 변환

    @Autowired
    BlogRepository blogRepository;

    @BeforeEach
    void setUp() {
        blogRepository.deleteAll(); // 테스트마다 DB 초기화
    }

    @DisplayName("addArticle: 글 생성에 성공한다")
    @Test
    void addArticle() throws Exception {
        // Given
        final String url = "/api/articles";
        final String title = "title";
        final String content = "content";
        final ArticleCreationRequest request = new ArticleCreationRequest(title, content);
        final String requestBody = objectMapper.writeValueAsString(request);

        // When
        ResultActions result = mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Then
        result.andExpect(status().isCreated());                 // ① 201 Created

        List<Article> articles = blogRepository.findAll();      // ③ DB 상태
        assertThat(articles.size()).isEqualTo(1);
        assertThat(articles.get(0).getTitle()).isEqualTo(title);
        assertThat(articles.get(0).getContent()).isEqualTo(content);
    }

    @DisplayName("findArticle: 글 1건 조회에 성공한다")
    @Test
    void findArticle() throws Exception {
        // Given
        final String url = "/api/articles/{id}";
        final String title = "title";
        final String content = "content";
        Article savedArticle = blogRepository.save(Article.builder()
                .title(title)
                .content(content)
                .build());

        // When
        ResultActions result = mockMvc.perform(get(url, savedArticle.getId()));

        // Then
        result.andExpect(status().isOk())                       // ① 200 OK
                .andExpect(jsonPath("$.title").value(title))    // ② 응답 JSON
                .andExpect(jsonPath("$.content").value(content));
    }

    @DisplayName("updateArticle: 글 수정에 성공한다")
    @Test
    void updateArticle() throws Exception {
        // Given
        final String url = "/api/articles/{id}";
        Article savedArticle = blogRepository.save(Article.builder()
                .title("title")
                .content("content")
                .build());

        final String newTitle = "new title";
        final String newContent = "new content";
        UpdateArticleRequest request = new UpdateArticleRequest(newTitle, newContent);
        final String requestBody = objectMapper.writeValueAsString(request);

        // When
        ResultActions result = mockMvc.perform(put(url, savedArticle.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Then
        result.andExpect(status().isOk());                      // ① 200 OK

        // ③ 응답만 보지 않고 DB를 다시 조회해서 실제로 바뀌었는지 확인
        Article article = blogRepository.findById(savedArticle.getId()).get();
        assertThat(article.getTitle()).isEqualTo(newTitle);
        assertThat(article.getContent()).isEqualTo(newContent);
    }

    @DisplayName("deleteArticle: 글 삭제에 성공한다")
    @Test
    void deleteArticle() throws Exception {
        // Given
        final String url = "/api/articles/{id}";
        Article savedArticle = blogRepository.save(Article.builder()
                .title("title")
                .content("content")
                .build());

        // When
        ResultActions result = mockMvc.perform(delete(url, savedArticle.getId()));

        // Then
        result.andExpect(status().isOk());                      // ① 200 OK

        List<Article> articles = blogRepository.findAll();      // ③ DB가 비었는지
        assertThat(articles).isEmpty();
    }

    @DisplayName("findAllArticles: 글 목록 조회에 성공한다")
    @Test
    void findAllArticles() throws Exception {
        // Given
        final String url = "/api/articles";
        final String title1 = "title1";
        final String content1 = "content1";
        final String title2 = "title2";
        final String content2 = "content2";
        blogRepository.save(Article.builder().title(title1).content(content1).build());
        blogRepository.save(Article.builder().title(title2).content(content2).build());

        // When
        ResultActions result = mockMvc.perform(get(url)
                .accept(MediaType.APPLICATION_JSON));

        // Then
        result.andExpect(status().isOk())                       // ① 200 OK
                .andExpect(jsonPath("$.length()").value(2))     // ② 배열 길이
                .andExpect(jsonPath("$[0].title").value(title1)) // ③ 각 글의 값
                .andExpect(jsonPath("$[0].content").value(content1))
                .andExpect(jsonPath("$[1].title").value(title2))
                .andExpect(jsonPath("$[1].content").value(content2));
    }
}
