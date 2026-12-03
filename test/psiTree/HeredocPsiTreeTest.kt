package psiTree

import com.ansorgit.plugins.bash.lang.parser.BashElementTypes
import com.intellij.lang.ASTNode
import com.intellij.psi.impl.DebugUtil
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

// written as ${TAB} in the shell scripts, a literal tab is invisible
private const val TAB = "\t"

/**
 * PSI tree tests for heredocs. All inputs are valid in bash and ksh.
 * Bash only prints a warning "here-document ... delimited by end-of-file" for an unterminated heredoc,
 * the parser must not report an error. There's no "heredoc end marker" element in this case.
 */
class HeredocPsiTreeTest : AbstractBashPsiTreeTest() {

  @Test
  fun `unchanged - plain closer at column 0`() {
    val shellCommand = """cmd <<EOF
                          |select 1;
                          |EOF
                          |echo done""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cmd')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // unchanged: <<- strips leading tabs, the tab indented line is the closer
  @Test
  fun `unchanged - dash heredoc with tab indented closer`() {
    val shellCommand = """cmd <<-EOF
                          |${TAB}select 1;
                          |${TAB}EOF
                          |echo done""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cmd')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<-')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('\tselect 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker (ignoring tabs))('\tEOF')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // ---- start marker: the marker is a word, it ends at an unquoted metacharacter and bash removes quotes from it ----

  // B: the start marker ends at the redirect operator, ">>" appends to a.out
  @Test
  fun `B - marker followed by append redirect`() {
    val shellCommand = """bteq <<BTEQEOF>> a.out
                          |select 1;
                          |BTEQEOF
                          |echo done""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('bteq')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('BTEQEOF')
                             |        [PSI] BashRedirectExpr
                             |          PsiElement([Bash] >>)('>>')
                             |          PsiWhiteSpace(' ')
                             |          [PSI] bash combined word
                             |            PsiElement([Bash] word)('a.out')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('BTEQEOF')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: the start marker ends at the redirect operator
  @Test
  fun `B - marker followed by output redirect`() {
    val shellCommand = """cmd <<EOF>file
                          |select 1;
                          |EOF""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cmd')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |        [PSI] BashRedirectExpr
                             |          PsiElement([Bash] >)('>')
                             |          [PSI] bash combined word
                             |            PsiElement([Bash] word)('file')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: unchanged, the start marker ends at the pipe
  @Test
  fun `B - marker followed by pipe`() {
    val shellCommand = """cmd <<EOF|cmd2
                          |select 1;
                          |EOF""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] pipeline command
                             |      [PSI] Simple command
                             |        [PSI] BashGenericCommand
                             |          [PSI] bash combined word
                             |            PsiElement([Bash] word)('cmd')
                             |        PsiWhiteSpace(' ')
                             |        [PSI] BashRedirectList
                             |          PsiElement([Bash] heredoc marker tag)('<<')
                             |          [PSI] Bash heredoc start marker
                             |            PsiElement([Bash] heredoc start marker)('EOF')
                             |      PsiElement([Bash] |)('|')
                             |      [PSI] Simple command
                             |        [PSI] BashGenericCommand
                             |          [PSI] bash combined word
                             |            PsiElement([Bash] word)('cmd2')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: unchanged, the start marker ends at the semicolon
  @Test
  fun `B - marker followed by semicolon`() {
    val shellCommand = """cmd <<EOF;
                          |select 1;
                          |EOF""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cmd')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |    PsiElement([Bash] ;)(';')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: an escaped metacharacter is part of the marker, "E\>F" is closed by "E>F"
  @Test
  fun `B - escaped metacharacter is part of the marker`() {
    val shellCommand = """cat <<E\>F
                          |a
                          |E>F
                          |echo done
                          |""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cat')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('E\>F')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('a\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('E>F')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |  PsiElement([Bash] linefeed)('\n')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: bash reads a process substitution as part of the marker, "<<EOF<(ls)" is closed by "EOF<(ls)"
  @Test
  fun `B - process substitution is part of the marker`() {
    val shellCommand = """cat <<EOF<(ls)
                          |a
                          |EOF<(ls)
                          |echo done
                          |""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cat')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF<(ls)')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('a\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF<(ls)')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |  PsiElement([Bash] linefeed)('\n')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // B: ksh reads a process substitution after the marker as a separate word, "<<EOF<(cmd)" is closed by "EOF".
  // Bash reads "EOF<(cmd)" as the marker (see above), the first line which closes one of the markers chooses the reading.
  @Test
  fun `B - process substitution after the marker, ksh reading`() {
    val shellCommand = """cat <<EOF<(echo PS)
                          |a
                          |EOF
                          |echo done
                          |""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cat')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |      [PSI] bash combined word
                             |        [PSI] process substitution element
                             |          PsiElement([Bash] <)('<')
                             |          PsiElement([Bash] ()('(')
                             |          [PSI] Simple command
                             |            [PSI] BashGenericCommand
                             |              [PSI] bash combined word
                             |                PsiElement([Bash] word)('echo')
                             |            PsiWhiteSpace(' ')
                             |            [PSI] bash combined word
                             |              PsiElement([Bash] word)('PS')
                             |          PsiElement([Bash] ))(')')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('a\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |  PsiElement([Bash] linefeed)('\n')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // bash removes quotes from the marker, E"O"F is closed by "EOF"
  @Test
  fun `partially quoted marker is closed by the unquoted text`() {
    val shellCommand = """cat <<E"O"F
                          |a
                          |EOF
                          |echo done
                          |""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cat')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('E"O"F')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('a\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('EOF')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |  PsiElement([Bash] linefeed)('\n')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // bash removes quotes from the marker, E\(F is closed by "E(F" and not by the literal "E\(F"
  @Test
  fun `escaped marker is closed by the unquoted text`() {
    val shellCommand = """cat <<E\(F
                          |a
                          |E\(F
                          |E(F
                          |echo done
                          |""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cat')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('E\(F')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('a\nE\(F\n')
                             |    [PSI] Bash heredoc end marker
                             |      PsiElement([Bash] heredoc end marker)('E(F')
                             |  PsiElement([Bash] linefeed)('\n')
                             |  [PSI] Simple command
                             |    [PSI] BashGenericCommand
                             |      [PSI] bash combined word
                             |        PsiElement([Bash] word)('echo')
                             |    PsiWhiteSpace(' ')
                             |    [PSI] bash combined word
                             |      PsiElement([Bash] word)('done')
                             |  PsiElement([Bash] linefeed)('\n')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // ---- unterminated heredocs: the content runs to the end of the input, bash only prints a warning ----

  // A: no line closes the heredoc, the content runs to the end of the input
  @Test
  fun `A - unterminated heredoc runs to end of input`() {
    val shellCommand = """bteq<<BTEQEOF
                          |select 1;
                          |.QUIT;""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('bteq')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('BTEQEOF')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n.QUIT;')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // A: "BTEQEOF<TAB>" is not a closer, the rest of the input is heredoc content
  @Test
  fun `A - closer with trailing tab is heredoc content`() {
    val shellCommand = """bteq<<BTEQEOF
                          |select 1;
                          |BTEQEOF${TAB}
                          |echo done""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('bteq')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('BTEQEOF')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\nBTEQEOF\t\necho done')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // A: "    EOF" is not a closer outside of backticks, the rest of the input is heredoc content
  @Test
  fun `A - closer with leading spaces is heredoc content`() {
    val shellCommand = """cmd <<EOF
                          |select 1;
                          |    EOF
                          |echo done""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] bash composed command
                             |    [PSI] Simple command
                             |      [PSI] BashGenericCommand
                             |        [PSI] bash combined word
                             |          PsiElement([Bash] word)('cmd')
                             |      PsiWhiteSpace(' ')
                             |      [PSI] BashRedirectList
                             |        PsiElement([Bash] heredoc marker tag)('<<')
                             |        [PSI] Bash heredoc start marker
                             |          PsiElement([Bash] heredoc start marker)('EOF')
                             |    PsiElement([Bash] linefeed)('\n')
                             |    [PSI] bash here doc
                             |      PsiElement([Bash] here doc content)('select 1;\n    EOF\necho done')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // ---- heredocs in backtick commands: the closing backtick ends the heredoc, a backtick command has its own heredoc scope ----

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

  // C: heredoc inside of a backtick command inside of double quotes
  @Test
  fun `C - heredoc in backtick command in double quotes`() {
    val shellCommand = """x="`cmd << EOF
                          |select 1;
                          |EOF`"""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
                             |  [PSI] Simple command
                             |    [PSI] Bash var def
                             |      PsiElement([Bash] assignment_word)('x')
                             |      PsiElement([Bash] =)('=')
                             |      [PSI] Bash string
                             |        PsiElement([Bash] string begin)('"')
                             |        [PSI] PsiElement(backquote shellcommand)
                             |          PsiElement([Bash] backquote `)('`')
                             |          [PSI] bash composed command
                             |            [PSI] Simple command
                             |              [PSI] BashGenericCommand
                             |                [PSI] bash combined word
                             |                  PsiElement([Bash] word)('cmd')
                             |              PsiWhiteSpace(' ')
                             |              [PSI] BashRedirectList
                             |                PsiElement([Bash] heredoc marker tag)('<<')
                             |                PsiWhiteSpace(' ')
                             |                [PSI] Bash heredoc start marker
                             |                  PsiElement([Bash] heredoc start marker)('EOF')
                             |            PsiElement([Bash] linefeed)('\n')
                             |            [PSI] bash here doc
                             |              PsiElement([Bash] here doc content)('select 1;\n')
                             |            [PSI] Bash heredoc end marker
                             |              PsiElement([Bash] heredoc end marker)('EOF')
                             |          PsiElement([Bash] backquote `)('`')
                             |        PsiElement([Bash] string end)('"')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  // C: the backtick command in double quotes has the same tree as the unquoted backtick command
  @Test
  fun `C - quoted backtick command has same tree as unquoted`() {
    val quoted = """x="`cmd << EOF
                    |select 1;
                    |EOF`"""".trimMargin()
    val unquoted = """x=`cmd << EOF
                      |select 1;
                      |EOF`""".trimMargin()

    assertSameBackquoteTree(quoted, unquoted)
  }

  // C and D: the closing backtick ends the heredoc in double quotes, too
  @Test
  fun `C - quoted backtick command with tab indented closer has same tree as unquoted`() {
    val quoted = """x="`cmd << EOF
                    |select 1;
                    |${TAB}${TAB}EOF`"""".trimMargin()
    val unquoted = """x=`cmd << EOF
                      |select 1;
                      |${TAB}${TAB}EOF`""".trimMargin()

    assertSameBackquoteTree(quoted, unquoted)
  }

  // D: "<TAB><TAB>EOF" is not a closer for <<EOF, the closing backtick ends the heredoc
  @Test
  fun `D - closer indented with tabs in backtick command`() {
    val shellCommand = """x=`cmd <<EOF
                          |select 1;
                          |${TAB}${TAB}EOF`""".trimMargin()

    val expectedPsiTree = """|ASTWrapperPsiElement(FILE)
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
                             |                  PsiElement([Bash] word)('cmd')
                             |              PsiWhiteSpace(' ')
                             |              [PSI] BashRedirectList
                             |                PsiElement([Bash] heredoc marker tag)('<<')
                             |                [PSI] Bash heredoc start marker
                             |                  PsiElement([Bash] heredoc start marker)('EOF')
                             |            PsiElement([Bash] linefeed)('\n')
                             |            [PSI] bash here doc
                             |              PsiElement([Bash] here doc content)('select 1;\n\t\tEOF')
                             |          PsiElement([Bash] backquote `)('`')
                             |""".trimMargin()

    assertPsiTree(shellCommand, expectedPsiTree)
  }

  private fun assertSameBackquoteTree(quoted: String, unquoted: String) {
    val quotedBackquote = findBackquote(parse(quoted).node)
    val unquotedBackquote = findBackquote(parse(unquoted).node)

    Assertions.assertNotNull(quotedBackquote)
    Assertions.assertNotNull(unquotedBackquote)
    Assertions.assertEquals(DebugUtil.psiToString(unquotedBackquote!!.psi, false), DebugUtil.psiToString(quotedBackquote!!.psi, false))
  }

  private fun findBackquote(node: ASTNode): ASTNode? {
    if (node.elementType == BashElementTypes.BACKQUOTE_COMMAND) {
      return node
    }
    return node.getChildren(null).asSequence().mapNotNull { findBackquote(it) }.firstOrNull()
  }
}
