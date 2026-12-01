package jongwon.realworld.adapter.webapi;

import jakarta.transaction.Transactional;
import jongwon.realworld.RealWorldTestConfiguration;
import jongwon.realworld.application.provided.MemberRegister;
import jongwon.realworld.domain.MemberFixture;
import jongwon.realworld.domain.MemberRegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(RealWorldTestConfiguration.class)
class MemberApiTest {

    @Autowired
    MockMvcTester mvcTester;

    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    private MemberRegister memberRegister;

    @Test
    void register(){
        MemberRegisterRequest request = MemberFixture.createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        assertThat(mvcTester.post().uri("/api/members").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .hasStatusOk()
                .bodyJson()
                .hasPathSatisfying("$.email", value -> assertThat(value).isEqualTo(request.email()))
                .hasPathSatisfying("$.token", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.username", value -> assertThat(value).isEqualTo(request.username()))
                .hasPathSatisfying("$.bio", value -> assertThat(value).isNull())
                .hasPathSatisfying("$.image", value -> assertThat(value).isNull());
    }

    @Test
    void duplicateEmail(){
        memberRegister.register(MemberFixture.createMemberRegisterRequest());

        MemberRegisterRequest request = MemberFixture.createMemberRegisterRequest();
        String requestJson = objectMapper.writeValueAsString(request);

        MvcTestResult result = mvcTester.post().uri("/api/members").contentType(MediaType.APPLICATION_JSON)
                .content(requestJson).exchange();

        assertThat(result).apply(print()).hasStatus(HttpStatus.CONFLICT);
    }
}