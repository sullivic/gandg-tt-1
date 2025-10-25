package io.giftandgo.techtest.candidate.billsullivan.service.parser.lowerlevel;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LikesParserTest {

    private final LikesParser likesParser = new LikesParser(" ", 2);

    @Test
    void nullOrEmptyStringFailed() {
        // 1st] given+when
        boolean parseLikesOkEmptyString = likesParser.processLikes("");
        // 1st] then
        assertThat(parseLikesOkEmptyString).isFalse();
        // 2nd] given+when
        boolean parseLikesOkNullString = likesParser.processLikes(null);
        // 2nd] then
        assertThat(parseLikesOkNullString).isFalse();
        // 3rd] given+when
        boolean parseLikesOkStringButBlank = likesParser.processLikes("    ");
        // 3rd] then
        assertThat(parseLikesOkStringButBlank).isFalse();
    }

    @Test
    void validStringButInvalidStringFormatFailed() {
        // given+when
        boolean parseLikesOkInvalidStringFormat = likesParser.processLikes("Likes Avocados And Pears");
        // then
        assertThat(parseLikesOkInvalidStringFormat).isFalse();
    }

    @Test
    void validStringAndValidFloatFormatSuccess() {
        // given+when
        boolean parseLikesOkValidStringFormat = likesParser.processLikes("Likes Pears");
        // then
        assertThat(parseLikesOkValidStringFormat).isTrue();
    }
}
