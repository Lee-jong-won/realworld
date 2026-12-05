package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.support.BaseWebApiTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ArticleApiTest extends BaseWebApiTest {

}