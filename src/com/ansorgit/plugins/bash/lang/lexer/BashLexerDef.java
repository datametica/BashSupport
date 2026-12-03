/*
 * Copyright (c) Joachim Ansorg, mail@ansorg-it.com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.ansorgit.plugins.bash.lang.lexer;

import com.intellij.lexer.FlexLexer;

/**
 */
public interface BashLexerDef extends BashTokenTypes, FlexLexer {
    boolean isBash4();

    /**
     * Goes to the given state and stores the previous state on the stack of states.
     * This makes it possible to have several levels of lexing, e.g. for $(( 1+ $(echo 3) )).
     */
    void goToState(int newState);

    /**
     * Goes back to the previous state of the lexer. If there
     * is no previous state then YYINITIAL, the initial state, is chosen.
     */
    void backToPreviousState();

    void popStates(int lastStateToPop);

    boolean isInState(int state);

    /**
     * @return true if the lexer expects heredoc content which was started directly inside of a backtick command,
     * e.g. after "x=`cat <<EOF". A backtick in this state closes the backtick command.
     */
    boolean isHeredocExpectedInBackquote();

    /**
     * Bash and ksh read a process substitution directly after a heredoc marker differently.
     * For "<<EOF<(cmd)" bash uses the marker "EOF<(cmd)", ksh uses the marker "EOF" followed by the process substitution.
     * The reading is chosen by the first following line which closes one of the two markers.
     *
     * @param bashLength The length of the marker in the current token as read by bash
     * @param kshLength  The length of the marker in the current token as read by ksh
     * @param ignoreTabs True if leading tabs of the lines are ignored, i.e. for "<<-"
     * @return kshLength if a line closes the ksh marker before a line closes the bash marker, bashLength otherwise
     */
    int heredocMarkerLength(int bashLength, int kshLength, boolean ignoreTabs);

    int openParenthesisCount();

    void incOpenParenthesisCount();

    void decOpenParenthesisCount();

    boolean isParamExpansionHash();

    void setParamExpansionHash(boolean paramExpansionHash);

    boolean isParamExpansionWord();

    void setParamExpansionWord(boolean paramExpansionWord);

    boolean isParamExpansionOther();

    void setParamExpansionOther(boolean paramExpansionOther);

    boolean isInCaseBody();

    void setInCaseBody(boolean inCaseBody);

    StringLexingstate stringParsingState();

    boolean isEmptyConditionalCommand();

    void setEmptyConditionalCommand(boolean emptyConditionalCommand);

    HeredocLexingState heredocState();

    boolean isInHereStringContent();

    void enterHereStringContent();

    void leaveHereStringContent();
}
