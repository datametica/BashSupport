package psiTree

import org.junit.jupiter.api.Test

class HeredocInBacktickCommandTest : AbstractBashPsiTreeTest() {

  @Test
  fun `heredoc inside backtick command with end marker followed by backtick`() {
    val shellCommand = """x=`cat <<EOF
                          | select 1;
                          | exit ;
                          |EOF`
                          |echo done""".trimMargin()

    val expectedASTNodeString: String = """|ASTWrapperPsiElement(FILE)
                                           |  [PSI] Simple command
                                           |    [PSI] Bash var def
                                           |      PsiElement([Bash] assignment_word)('x')
                                           |      PsiElement([Bash] =)('=')
                                           |      [PSI] bash combined word
                                           |        [PSI] PsiElement(backquote shellcommand)
                                           |          PsiElement([Bash] backquote `)('`')
                                           |          [PSI] bash composed command
                                           |            [PSI] Simple command
                                           |              [PSI] BashGenericCommand
                                           |                [PSI] bash combined word
                                           |                  PsiElement([Bash] word)('cat')
                                           |              PsiWhiteSpace(' ')
                                           |              [PSI] BashRedirectList
                                           |                PsiElement([Bash] heredoc marker tag)('<<')
                                           |                [PSI] Bash heredoc start marker
                                           |                  PsiElement([Bash] heredoc start marker)('EOF')
                                           |            PsiElement([Bash] linefeed)('\n')
                                           |            [PSI] bash here doc
                                           |              PsiElement([Bash] here doc content)(' select 1;\n exit ;\n')
                                           |            [PSI] Bash heredoc end marker
                                           |              PsiElement([Bash] heredoc end marker)('EOF')
                                           |          PsiElement([Bash] backquote `)('`')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('echo')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] bash combined word
                                           |      PsiElement([Bash] word)('done')
                                           |""".trimMargin()

    assertPsiTree(shellCommand, expectedASTNodeString)
  }

  // " EOF" is not a valid end marker for "<<EOF", bash terminates the heredoc at the closing backtick instead
  // and prints "warning: here-document at line N delimited by end-of-file (wanted `EOF')"
  @Test
  fun `heredoc inside backtick command with indented end marker followed by backtick`() {
    val shellCommand = """x=`cat <<EOF
                          | select 1;
                          | exit ;
                          | EOF`
                          |echo done""".trimMargin()

    val expectedASTNodeString: String = """|ASTWrapperPsiElement(FILE)
                                           |  [PSI] Simple command
                                           |    [PSI] Bash var def
                                           |      PsiElement([Bash] assignment_word)('x')
                                           |      PsiElement([Bash] =)('=')
                                           |      [PSI] bash combined word
                                           |        [PSI] PsiElement(backquote shellcommand)
                                           |          PsiElement([Bash] backquote `)('`')
                                           |          [PSI] bash composed command
                                           |            [PSI] Simple command
                                           |              [PSI] BashGenericCommand
                                           |                [PSI] bash combined word
                                           |                  PsiElement([Bash] word)('cat')
                                           |              PsiWhiteSpace(' ')
                                           |              [PSI] BashRedirectList
                                           |                PsiElement([Bash] heredoc marker tag)('<<')
                                           |                [PSI] Bash heredoc start marker
                                           |                  PsiElement([Bash] heredoc start marker)('EOF')
                                           |            PsiElement([Bash] linefeed)('\n')
                                           |            [PSI] bash here doc
                                           |              PsiElement([Bash] here doc content)(' select 1;\n exit ;\n EOF')
                                           |          PsiElement([Bash] backquote `)('`')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('echo')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] bash combined word
                                           |      PsiElement([Bash] word)('done')
                                           |""".trimMargin()

    assertPsiTree(shellCommand, expectedASTNodeString)
  }

  // the unterminated heredoc B ends at the closing backtick, the heredoc A opened before the backtick command
  // is still expected and is read after the line of the backtick command
  @Test
  fun `unterminated heredoc in backtick command does not affect outer heredoc`() {
    val shellCommand = """cat <<A; x=`cat <<B
                          |b
                          | B`
                          |a
                          |A
                          |echo done""".trimMargin()

    val expectedASTNodeString: String = """|ASTWrapperPsiElement(FILE)
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('cat')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] BashRedirectList
                                           |      PsiElement([Bash] heredoc marker tag)('<<')
                                           |      [PSI] Bash heredoc start marker
                                           |        PsiElement([Bash] heredoc start marker)('A')
                                           |  PsiElement([Bash] ;)(';')
                                           |  PsiWhiteSpace(' ')
                                           |  [PSI] bash composed command
                                           |    [PSI] Simple command
                                           |      [PSI] Bash var def
                                           |        PsiElement([Bash] assignment_word)('x')
                                           |        PsiElement([Bash] =)('=')
                                           |        [PSI] bash combined word
                                           |          [PSI] PsiElement(backquote shellcommand)
                                           |            PsiElement([Bash] backquote `)('`')
                                           |            [PSI] bash composed command
                                           |              [PSI] Simple command
                                           |                [PSI] BashGenericCommand
                                           |                  [PSI] bash combined word
                                           |                    PsiElement([Bash] word)('cat')
                                           |                PsiWhiteSpace(' ')
                                           |                [PSI] BashRedirectList
                                           |                  PsiElement([Bash] heredoc marker tag)('<<')
                                           |                  [PSI] Bash heredoc start marker
                                           |                    PsiElement([Bash] heredoc start marker)('B')
                                           |              PsiElement([Bash] linefeed)('\n')
                                           |              [PSI] bash here doc
                                           |                PsiElement([Bash] here doc content)('b\n B')
                                           |            PsiElement([Bash] backquote `)('`')
                                           |    PsiElement([Bash] linefeed)('\n')
                                           |    [PSI] bash here doc
                                           |      PsiElement([Bash] here doc content)('a\n')
                                           |    [PSI] Bash heredoc end marker
                                           |      PsiElement([Bash] heredoc end marker)('A')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('echo')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] bash combined word
                                           |      PsiElement([Bash] word)('done')
                                           |""".trimMargin()

    assertPsiTree(shellCommand, expectedASTNodeString)
  }

  // the content of a backtick command is a separate script, the heredoc A is read after the backtick command
  @Test
  fun `multi-line backtick command with pending outer heredoc`() {
    val shellCommand = """cat <<A; x=`echo foo
                          |bar`
                          |a
                          |A
                          |echo done""".trimMargin()

    val expectedASTNodeString: String = """|ASTWrapperPsiElement(FILE)
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('cat')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] BashRedirectList
                                           |      PsiElement([Bash] heredoc marker tag)('<<')
                                           |      [PSI] Bash heredoc start marker
                                           |        PsiElement([Bash] heredoc start marker)('A')
                                           |  PsiElement([Bash] ;)(';')
                                           |  PsiWhiteSpace(' ')
                                           |  [PSI] bash composed command
                                           |    [PSI] Simple command
                                           |      [PSI] Bash var def
                                           |        PsiElement([Bash] assignment_word)('x')
                                           |        PsiElement([Bash] =)('=')
                                           |        [PSI] bash combined word
                                           |          [PSI] PsiElement(backquote shellcommand)
                                           |            PsiElement([Bash] backquote `)('`')
                                           |            [PSI] Simple command
                                           |              [PSI] BashGenericCommand
                                           |                [PSI] bash combined word
                                           |                  PsiElement([Bash] word)('echo')
                                           |              PsiWhiteSpace(' ')
                                           |              [PSI] bash combined word
                                           |                PsiElement([Bash] word)('foo')
                                           |            PsiElement([Bash] linefeed)('\n')
                                           |            [PSI] Simple command
                                           |              [PSI] BashGenericCommand
                                           |                [PSI] bash combined word
                                           |                  PsiElement([Bash] word)('bar')
                                           |            PsiElement([Bash] backquote `)('`')
                                           |    PsiElement([Bash] linefeed)('\n')
                                           |    [PSI] bash here doc
                                           |      PsiElement([Bash] here doc content)('a\n')
                                           |    [PSI] Bash heredoc end marker
                                           |      PsiElement([Bash] heredoc end marker)('A')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('echo')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] bash combined word
                                           |      PsiElement([Bash] word)('done')
                                           |""".trimMargin()

    assertPsiTree(shellCommand, expectedASTNodeString)
  }

  // bash ends the heredoc at the closing backtick on the same line, "foo" and "EOF" are commands
  @Test
  fun `heredoc start marker followed by closing backtick`() {
    val shellCommand = """x=`cat <<EOF`
                          |foo
                          |EOF
                          |echo done""".trimMargin()

    val expectedASTNodeString: String = """|ASTWrapperPsiElement(FILE)
                                           |  [PSI] Simple command
                                           |    [PSI] Bash var def
                                           |      PsiElement([Bash] assignment_word)('x')
                                           |      PsiElement([Bash] =)('=')
                                           |      [PSI] bash combined word
                                           |        [PSI] PsiElement(backquote shellcommand)
                                           |          PsiElement([Bash] backquote `)('`')
                                           |          [PSI] Simple command
                                           |            [PSI] BashGenericCommand
                                           |              [PSI] bash combined word
                                           |                PsiElement([Bash] word)('cat')
                                           |            PsiWhiteSpace(' ')
                                           |            [PSI] BashRedirectList
                                           |              PsiElement([Bash] heredoc marker tag)('<<')
                                           |              [PSI] Bash heredoc start marker
                                           |                PsiElement([Bash] heredoc start marker)('EOF')
                                           |          PsiElement([Bash] backquote `)('`')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('foo')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('EOF')
                                           |  PsiElement([Bash] linefeed)('\n')
                                           |  [PSI] Simple command
                                           |    [PSI] BashGenericCommand
                                           |      [PSI] bash combined word
                                           |        PsiElement([Bash] word)('echo')
                                           |    PsiWhiteSpace(' ')
                                           |    [PSI] bash combined word
                                           |      PsiElement([Bash] word)('done')
                                           |""".trimMargin()

    assertPsiTree(shellCommand, expectedASTNodeString)
  }
}
