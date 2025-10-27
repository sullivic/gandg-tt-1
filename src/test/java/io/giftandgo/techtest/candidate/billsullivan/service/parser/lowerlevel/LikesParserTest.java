package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

public class LikesParserTest {

    private static final LikesParser LIKES_PARSER = new LikesParserImpl(" ", 2);

    @ParameterizedTest
    @CsvSource(quoteCharacter = '"', nullValues = { "NULL" }, textBlock = """
            ""
            "NULL"
            "     "
    """)
//    @Test
    void nullOrEmptyStringFailed(String inputParamToBeParsed) {

        // 1st+2nd+3rd] given+when
        boolean parseLikesOk = LIKES_PARSER.processLikes(inputParamToBeParsed);
        // 1st+2nd+3rd] then
        assertThat(parseLikesOk).isFalse();

//
//        // 1st] given+when
//        boolean parseLikesOkEmptyString = likesParser.processLikes("");
//        // 1st] then
//        assertThat(parseLikesOkEmptyString).isFalse();
//        // 2nd] given+when
//        boolean parseLikesOkNullString = likesParser.processLikes(null);
//        // 2nd] then
//        assertThat(parseLikesOkNullString).isFalse();
//        // 3rd] given+when
//        boolean parseLikesOkStringButBlank = likesParser.processLikes("    ");
//        // 3rd] then
//        assertThat(parseLikesOkStringButBlank).isFalse();
    }

    @Test
    void validStringButInvalidStringFormatFailed() {
        // given+when
        boolean parseLikesOkInvalidStringFormat = LIKES_PARSER.processLikes("Likes Avocados And Pears");
        // then
        assertThat(parseLikesOkInvalidStringFormat).isFalse();
    }

    @Test
    void validStringAndValidFloatFormatSuccess() {
        // given+when
        boolean parseLikesOkValidStringFormat = LIKES_PARSER.processLikes("Likes Pears");
        // then
        assertThat(parseLikesOkValidStringFormat).isTrue();
    }
}
