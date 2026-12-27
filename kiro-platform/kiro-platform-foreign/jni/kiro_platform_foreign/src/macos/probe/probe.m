/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

#include "call.h"

#import <Foundation/Foundation.h>
#include <stdio.h>
#include <stdlib.h>

typedef struct Mixed {
    char letter;
    double weight;
    float share;
    int count;
} Mixed;

typedef struct Pair {
    int first;
    int second;
} Pair;

@interface Subject : NSObject
- (double)area:(NSRect)area scale:(float)scale isRaised:(BOOL)is_raised;
- (long)words:(long)first b:(long)b c:(long)c d:(long)d e:(long)e f:(char)f g:(short)g h:(BOOL)h i:(int)last;
- (double)decimals:(double)first
                 b:(double)b
                 c:(double)c
                 d:(double)d
                 e:(double)e
                 f:(double)f
                 g:(double)g
                 h:(double)h
                 i:(float)last;
- (double)mixed:(Mixed)mixed after:(int)after;
- (long)range:(NSRange)range;
- (long)pair:(Pair)pair;
- (float)half;
- (signed char)below;
- (unsigned int)large;
- (BOOL)isReady;
- (NSRange)whole;
- (void)fail;
@end

@implementation Subject
- (double)area:(NSRect)area scale:(float)scale isRaised:(BOOL)is_raised {
    const double sum = area.origin.x + area.origin.y * 10 + area.size.width * 100 + area.size.height * 1000;
    return is_raised ? sum * scale : 0;
}

- (long)words:(long)first b:(long)b c:(long)c d:(long)d e:(long)e f:(char)f g:(short)g h:(BOOL)h i:(int)last {
    const long front = first + b * 10 + c * 100 + d * 1000 + e * 10000;
    return h ? front + f * 100000L + g * 1000000L + last * 10000000L : 0;
}

- (double)decimals:(double)first
                 b:(double)b
                 c:(double)c
                 d:(double)d
                 e:(double)e
                 f:(double)f
                 g:(double)g
                 h:(double)h
                 i:(float)last {
    const double front = first + b * 10 + c * 100 + d * 1000 + e * 10000;
    return front + f * 100000 + g * 1000000 + h * 10000000 + last * 100000000.0;
}

- (double)mixed:(Mixed)mixed after:(int)after {
    return mixed.letter + mixed.weight * 10 + mixed.share * 100.0 + mixed.count * 1000 + after * 10000;
}

- (long)range:(NSRange)range {
    return (long)(range.location + range.length * 10);
}

- (long)pair:(Pair)pair {
    return pair.first + pair.second;
}

- (float)half {
    return 0.5F;
}

- (signed char)below {
    return -3;
}

- (unsigned int)large {
    return 0xF0000000U;
}

- (BOOL)isReady {
    return YES;
}

- (NSRange)whole {
    return NSMakeRange(1, 2);
}

- (void)fail {
    [NSException raise:@"Expected" format:@"The guard has to catch this one."];
}
@end

static int probe_failures = 0;

static void probe_expect(const char* name, bool is_right) {
    if (!is_right) {
        probe_failures += 1;
        (void)fprintf(stderr, "The guard of Objective-C fails on this processor with %s.\n", name);
    }
}

static int64_t probe_word(double number) {
    int64_t word = 0;
    memcpy(&word, &number, sizeof(word));
    return word;
}

static Refusal probe_send(id receiver, SEL selector, Answer answer, Words words, int64_t* result) {
    Call call = {0};
    const Class type = object_getClass(receiver);
    const Message message = {.receiver = receiver, .type = type, .selector = selector, .answer = answer};
    const Refusal refusal = call_message(&call, &message, &words);
    if (refusal == REFUSAL_NONE) {
        *result = call_run(&call, class_getMethodImplementation(type, selector));
    }
    return refusal;
}

static bool probe_answers(id receiver, SEL selector, Answer answer, Words words, int64_t expected) {
    int64_t result = 0;
    return probe_send(receiver, selector, answer, words, &result) == REFUSAL_NONE && result == expected;
}

static bool probe_refuses(id receiver, SEL selector, Answer answer, Words words, Refusal expected) {
    int64_t result = 0;
    return probe_send(receiver, selector, answer, words, &result) == expected;
}

static Words probe_decimals(size_t count) {
    Words words = {.count = count, .decimals = (1U << count) - 1};
    for (size_t index = 0; index < count; index++) {
        words.values[index] = probe_word((double)index + 1);
    }
    return words;
}

static void probe_arguments(Subject* subject) {
    Words area = probe_decimals(5);
    area.values[5] = 1;
    area.count = 6;
    const Words words = {.values = {1, 2, 3, 4, 5, 6, 7, 1, 8}, .count = 9};
    const Words mixed = {.values = {1, probe_word(2), probe_word(3), 4, 5}, .count = 5, .decimals = 0x6};
    const Words range = {.values = {1, 2}, .count = 2};
    probe_expect("a rectangle, a float and a flag",
                 probe_answers(subject, @selector(area:scale:isRaised:), ANSWER_DECIMAL, area, probe_word(21605)));
    probe_expect("more integers than registers",
                 probe_answers(subject, @selector(words:b:c:d:e:f:g:h:i:), ANSWER_INTEGER, words, 87654321));
    probe_expect("more decimals than registers",
                 probe_answers(subject, @selector(decimals:b:c:d:e:f:g:h:i:), ANSWER_DECIMAL, probe_decimals(9),
                               probe_word(987654321)));
    probe_expect("a structure of several kinds",
                 probe_answers(subject, @selector(mixed:after:), ANSWER_DECIMAL, mixed, probe_word(54321)));
    probe_expect("a range", probe_answers(subject, @selector(range:), ANSWER_INTEGER, range, 21));
}

static void probe_results(Subject* subject) {
    const Words none = {0};
    probe_expect("a float", probe_answers(subject, @selector(half), ANSWER_DECIMAL, none, probe_word(0.5)));
    probe_expect("a negative byte", probe_answers(subject, @selector(below), ANSWER_INTEGER, none, -3));
    probe_expect("a large unsigned number",
                 probe_answers(subject, @selector(large), ANSWER_INTEGER, none, 0xF0000000LL));
    probe_expect("a flag", probe_answers(subject, @selector(isReady), ANSWER_INTEGER, none, 1));
}

static void probe_refusals(Subject* subject) {
    const Words none = {0};
    const Words pair = {.values = {1, 2}, .count = 2};
    probe_expect("an unknown message",
                 probe_refuses(subject, @selector(objectAtIndex:), ANSWER_INTEGER, pair, REFUSAL_UNKNOWN));
    probe_expect("a missing argument",
                 probe_refuses(subject, @selector(range:), ANSWER_INTEGER, none, REFUSAL_ARGUMENTS));
    probe_expect("a structure it cannot pass",
                 probe_refuses(subject, @selector(pair:), ANSWER_INTEGER, pair, REFUSAL_ARGUMENTS));
    probe_expect("a structure as answer", probe_refuses(subject, @selector(whole), ANSWER_NONE, none, REFUSAL_ANSWER));
}

static bool probe_catches(Subject* subject) {
    int64_t result = 0;
    @try {
        probe_send(subject, @selector(fail), ANSWER_NONE, (Words){0}, &result);
    } @catch (NSException* exception) {
        return [exception.name isEqualToString:@"Expected"];
    }
    return false;
}

int main(void) {
    @autoreleasepool {
        Subject* const subject = [[[Subject alloc] init] autorelease];
        probe_arguments(subject);
        probe_results(subject);
        probe_refusals(subject);
        probe_expect("an exception", probe_catches(subject));
    }
    return probe_failures == 0 ? EXIT_SUCCESS : EXIT_FAILURE;
}
