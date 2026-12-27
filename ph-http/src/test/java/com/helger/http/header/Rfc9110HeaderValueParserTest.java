/*
 * Copyright (C) 2014-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.http.header;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.http.RFC7230Helper;
import com.helger.unittest.property.Generators;
import com.helger.unittest.property.IGenerator;
import com.helger.unittest.property.PropertyChecker;

/**
 * Test class for class {@link Rfc9110HeaderValueParser}.
 *
 * @author Philip Helger
 */
public final class Rfc9110HeaderValueParserTest
{
  /** All characters allowed in quoted strings, plus the ones that need escaping */
  private static final IGenerator <String> QUOTABLE = Generators.oneOf (Generators.strings ("\t \"\\,;=aq\u0080\u00e4\u00ff",
                                                                                            0,
                                                                                            12),
                                                                        Generators.strings (' ', '~', 0, 12));

  /** Text that looks like a header value, but is mostly invalid */
  private static final IGenerator <String> HEADER_LIKE_TEXT = Generators.oneOf (Generators.strings (",;\"\\= \tq0.5a/*",
                                                                                                    0,
                                                                                                    40),
                                                                                Generators.unicodeStrings (0, 40));

  /** RFC 9110 tokens */
  private static final IGenerator <String> TOKENS = Generators.strings ("abcxyz019!#$%&'*+-.^_`|~", 1, 8);

  @NonNull
  private static String _quote (@NonNull final String s)
  {
    final StringBuilder aSB = new StringBuilder ("\"");
    for (final char c : s.toCharArray ())
    {
      if (c == '"' || c == '\\')
        aSB.append ('\\');
      aSB.append (c);
    }
    return aSB.append ('"').toString ();
  }

  @NonNull
  private static ICommonsList <String> _list (@NonNull final String... aElements)
  {
    return new CommonsArrayList <> (aElements);
  }

  @Test
  public void testIsValidQuotedStringChar ()
  {
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\t'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar (' '));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('!'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('#'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('['));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar (']'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('~'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\u0080'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\u00ff'));

    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('"'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\\'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\0'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\r'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\n'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\u007f'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\u0100'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedStringChar ('\u20ac'));
  }

  @Test
  public void testIsValidQuotedPairChar ()
  {
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\t'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar (' '));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar ('"'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\\'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar ('a'));
    assertTrue (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\u00e4'));

    assertFalse (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\0'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\r'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\n'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\u007f'));
    assertFalse (Rfc9110HeaderValueParser.isValidQuotedPairChar ('\u20ac'));
  }

  @Test
  public void testGetUnquoted ()
  {
    assertEquals ("", Rfc9110HeaderValueParser.getUnquoted ("\"\""));
    assertEquals ("abc", Rfc9110HeaderValueParser.getUnquoted ("\"abc\""));
    assertEquals ("a;q=0, b", Rfc9110HeaderValueParser.getUnquoted ("\"a;q=0, b\""));
    assertEquals ("a\"b", Rfc9110HeaderValueParser.getUnquoted ("\"a\\\"b\""));
    assertEquals ("a\\b", Rfc9110HeaderValueParser.getUnquoted ("\"a\\\\b\""));
    // Any escaped char is taken literally
    assertEquals ("ab", Rfc9110HeaderValueParser.getUnquoted ("\"\\a\\b\""));

    assertNull (Rfc9110HeaderValueParser.getUnquoted (null));
    assertNull (Rfc9110HeaderValueParser.getUnquoted (""));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\""));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("abc"));
    // Unterminated
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"abc"));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"abc\\\""));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"abc\\"));
    // Content after the closing quote
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"abc\"d"));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"abc\" "));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"a\"\"b\""));
    // Invalid characters
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"a\nb\""));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"a\\\nb\""));
    assertNull (Rfc9110HeaderValueParser.getUnquoted ("\"\u20ac\""));
  }

  @Test
  public void testGetListElements ()
  {
    assertEquals (_list (), Rfc9110HeaderValueParser.getListElements (null));
    assertEquals (_list (), Rfc9110HeaderValueParser.getListElements (""));
    assertEquals (_list (), Rfc9110HeaderValueParser.getListElements (" "));
    assertEquals (_list (), Rfc9110HeaderValueParser.getListElements (","));
    assertEquals (_list (), Rfc9110HeaderValueParser.getListElements (" , ,\t,"));
    assertEquals (_list ("a"), Rfc9110HeaderValueParser.getListElements ("a"));
    assertEquals (_list ("a"), Rfc9110HeaderValueParser.getListElements (" a ,"));
    assertEquals (_list ("a", "b"), Rfc9110HeaderValueParser.getListElements ("a,b"));
    // Examples from RFC 9110, 5.6.1.2
    assertEquals (_list ("foo", "bar"), Rfc9110HeaderValueParser.getListElements ("foo,bar"));
    assertEquals (_list ("foo", "bar"), Rfc9110HeaderValueParser.getListElements ("foo ,bar,"));
    assertEquals (_list ("foo", "bar", "charlie"), Rfc9110HeaderValueParser.getListElements ("foo , ,bar,charlie"));

    // Commas in quoted strings
    assertEquals (_list ("a;x=\"1,2\"", "b"), Rfc9110HeaderValueParser.getListElements ("a;x=\"1,2\", b"));
    assertEquals (_list ("\"a,b\"", "\"c\""), Rfc9110HeaderValueParser.getListElements ("\"a,b\", \"c\""));
    // Escaped quote does not end the quoted string
    assertEquals (_list ("a;x=\"1\\\",2\"", "b"), Rfc9110HeaderValueParser.getListElements ("a;x=\"1\\\",2\", b"));
    // Escaped backslash does
    assertEquals (_list ("a;x=\"1\\\\\"", "2"), Rfc9110HeaderValueParser.getListElements ("a;x=\"1\\\\\",2"));
    // Unterminated quoted string takes the rest
    assertEquals (_list ("a;x=\"1,2"), Rfc9110HeaderValueParser.getListElements ("a;x=\"1,2"));
    assertEquals (_list ("a;x=\"\\"), Rfc9110HeaderValueParser.getListElements ("a;x=\"\\"));
  }

  @Test
  public void testParseElementValueOnly ()
  {
    Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("text/html");
    assertEquals ("text/html", e.getValue ());
    assertTrue (e.hasValue ());
    assertFalse (e.hasParameters ());
    assertEquals (0, e.getParameterCount ());

    e = Rfc9110HeaderValueParser.parseElement ("");
    assertEquals ("", e.getValue ());
    assertFalse (e.hasValue ());
    assertFalse (e.hasParameters ());

    e = Rfc9110HeaderValueParser.parseElement (" text/html ; ");
    assertEquals ("text/html", e.getValue ());
    assertFalse (e.hasParameters ());

    e = Rfc9110HeaderValueParser.parseElement ("a;;;");
    assertEquals ("a", e.getValue ());
    assertFalse (e.hasParameters ());
  }

  @Test
  public void testParseElementParameters ()
  {
    final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("text/html; level=1 ;Q=0.4;ext=\"a;b,c\\\"d\"");
    assertEquals ("text/html", e.getValue ());
    assertEquals (3, e.getParameterCount ());
    assertEquals (new CommonsArrayList <> (new Rfc9110HeaderParameter ("level", "1"),
                                           new Rfc9110HeaderParameter ("Q", "0.4"),
                                           new Rfc9110HeaderParameter ("ext", "a;b,c\"d")),
                  e.getAllParameters ());
    assertEquals ("1", e.getFirstParameterValue ("level"));
    assertEquals ("0.4", e.getFirstParameterValue ("q"));
    assertEquals ("0.4", e.getFirstParameterValue ("Q"));
    assertEquals ("a;b,c\"d", e.getFirstParameterValue ("EXT"));
    assertNull (e.getFirstParameterValue ("x"));
    assertNull (e.getFirstParameterValue (null));
    assertEquals (0, e.getFirstParameterIndex ("level"));
    assertEquals (1, e.getFirstParameterIndex ("q"));
    assertEquals (2, e.getFirstParameterIndex ("ext"));
    assertEquals (-1, e.getFirstParameterIndex ("x"));

    // The returned list is a copy
    e.getAllParameters ().clear ();
    assertEquals (3, e.getParameterCount ());
  }

  @Test
  public void testParseElementDuplicateParameters ()
  {
    final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("a;q=0.1;Q=0.2");
    assertEquals (2, e.getParameterCount ());
    // The first one wins
    assertEquals ("0.1", e.getFirstParameterValue ("q"));
  }

  @Test
  public void testParseElementEmptyQuotedValue ()
  {
    final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("a;x=\"\"");
    assertEquals ("", e.getFirstParameterValue ("x"));
  }

  @Test
  public void testParseElementLenientWhitespace ()
  {
    // Not allowed by RFC 9110, but accepted
    final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("a ; q = 0.5 ;\tx\t=\t\"y\"");
    assertEquals ("a", e.getValue ());
    assertEquals ("0.5", e.getFirstParameterValue ("q"));
    assertEquals ("y", e.getFirstParameterValue ("x"));
  }

  @Test
  public void testParseElementInvalidParameters ()
  {
    for (final String sParam : new String [] { "whatsoever",
                                               "=1",
                                               "x=",
                                               "x =  ",
                                               "a b=1",
                                               "x/y=1",
                                               "x=a b",
                                               "x=a/b",
                                               "x=\"a\"b",
                                               "x=\"a\" b",
                                               "x=\"a\nb\"",
                                               "x=\u00e4" })
    {
      // The invalid parameter is skipped, the others are kept
      final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("v;a=1;" + sParam + ";z=2");
      assertEquals (sParam, "v", e.getValue ());
      assertEquals (sParam, "1", e.getFirstParameterValue ("a"));
      assertEquals (sParam, "2", e.getFirstParameterValue ("z"));
      assertEquals (sParam, 2, e.getParameterCount ());
    }
  }

  @Test
  public void testParseElementUnterminatedQuote ()
  {
    // The unterminated quoted string swallows the rest
    final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement ("v;a=1;x=\"a;z=2");
    assertEquals ("v", e.getValue ());
    assertEquals (1, e.getParameterCount ());
    assertEquals ("1", e.getFirstParameterValue ("a"));
  }

  @Test
  public void testParseList ()
  {
    final ICommonsList <Rfc9110HeaderElement> aList = Rfc9110HeaderValueParser.parseList ("text/html;q=\"0,5\", , */*;q=0.1,;q=1");
    assertEquals (3, aList.size ());
    assertEquals ("text/html", aList.get (0).getValue ());
    assertEquals ("0,5", aList.get (0).getFirstParameterValue ("q"));
    assertEquals ("*/*", aList.get (1).getValue ());
    assertEquals ("0.1", aList.get (1).getFirstParameterValue ("q"));
    assertEquals ("", aList.get (2).getValue ());
    assertEquals ("1", aList.get (2).getFirstParameterValue ("q"));

    assertTrue (Rfc9110HeaderValueParser.parseList (null).isEmpty ());
    assertTrue (Rfc9110HeaderValueParser.parseList (" ,, ").isEmpty ());
  }

  @Test
  public void testUnquoteRoundTrip ()
  {
    new PropertyChecker ().forAll (QUOTABLE, s -> assertEquals (s, Rfc9110HeaderValueParser.getUnquoted (_quote (s))));
  }

  @Test
  public void testQuotedParameterRoundTrip ()
  {
    new PropertyChecker ().forAll (TOKENS, TOKENS, QUOTABLE, (sValue, sName, sParamValue) -> {
      final Rfc9110HeaderElement e = Rfc9110HeaderValueParser.parseElement (sValue +
                                                                            ";" +
                                                                            sName +
                                                                            "=" +
                                                                            _quote (sParamValue) +
                                                                            ";q=0.5");
      assertEquals (sValue, e.getValue ());
      assertEquals (new CommonsArrayList <> (new Rfc9110HeaderParameter (sName, sParamValue),
                                             new Rfc9110HeaderParameter ("q", "0.5")),
                    e.getAllParameters ());
    });
  }

  @Test
  public void testListRoundTrip ()
  {
    final IGenerator <String> aElements = Generators.oneOf (TOKENS,
                                                            QUOTABLE.map (s -> "e;p=" + _quote (s)));
    new PropertyChecker ().forAll (Generators.lists (aElements, 0, 6), aExpected -> {
      final String sHeader = String.join (" , ", aExpected);
      assertEquals (aExpected, Rfc9110HeaderValueParser.getListElements (sHeader));
    });
  }

  @Test
  public void testArbitraryInputNeverFails ()
  {
    new PropertyChecker ().forAll (HEADER_LIKE_TEXT, sHeader -> {
      final ICommonsList <Rfc9110HeaderElement> aList = Rfc9110HeaderValueParser.parseList (sHeader);
      assertNotNull (aList);
      for (final Rfc9110HeaderElement e : aList)
      {
        assertEquals (e.getValue ().trim (), e.getValue ());
        for (final Rfc9110HeaderParameter p : e.getAllParameters ())
          assertTrue (RFC7230Helper.isValidToken (p.getName ()));
      }
      final List <String> aElements = Rfc9110HeaderValueParser.getListElements (sHeader);
      for (final String s : aElements)
      {
        assertFalse (s.isEmpty ());
        assertEquals (s.trim (), s);
      }
    });
  }
}
