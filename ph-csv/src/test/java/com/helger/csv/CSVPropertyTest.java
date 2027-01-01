/*
 * Copyright 2005 Bytecode Pty Ltd.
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
package com.helger.csv;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.util.List;

import org.jspecify.annotations.NonNull;
import org.junit.Test;

import com.helger.base.io.nonblocking.NonBlockingStringReader;
import com.helger.base.io.nonblocking.NonBlockingStringWriter;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.unittest.property.Generators;
import com.helger.unittest.property.IGenerator;
import com.helger.unittest.property.PropertyChecker;

/**
 * Property based tests for {@link CSVWriter} and {@link CSVReader}: everything written must be read
 * back unchanged.
 *
 * @author Philip Helger
 */
public final class CSVPropertyTest
{
  /** Separators, quotes, line ends, whitespace and letters */
  private static final IGenerator <String> FIELDS = Generators.oneOf (Generators.strings (",;\"'\\\r\n \tab", 0, 10),
                                                                      Generators.unicodeStrings (0, 10));

  /** Lists of records with at least one field each. */
  private static final IGenerator <List <List <String>>> LINES = _lines (FIELDS);

  /** Like {@link #FIELDS} but with all the characters used by the custom configurations */
  private static final IGenerator <String> FIELDS_ALL_SPECIAL = Generators.oneOf (Generators.strings (",;|\t\"'\\~\r\n ab",
                                                                                                      0,
                                                                                                      10),
                                                                                  Generators.unicodeStrings (0, 10));

  /** Fields without line breaks, so that one record is one physical line */
  private static final IGenerator <String> FIELDS_SINGLE_LINE = Generators.strings (",;\"'\\ \tab", 0, 10);

  /** Text that looks like CSV, but is mostly invalid */
  private static final IGenerator <String> CSV_LIKE_TEXT = Generators.strings (",;\"'\\\r\n \tab", 0, 60);

  @NonNull
  private static IGenerator <List <List <String>>> _lines (@NonNull final IGenerator <String> aFields)
  {
    return Generators.lists (Generators.lists (aFields, 1, 6), 0, 6);
  }

  @NonNull
  private static String _write (@NonNull final List <List <String>> aLines,
                                final char cSeparator,
                                final char cQuote,
                                final char cEscape,
                                @NonNull final String sLineEnd,
                                final boolean bAvoidFinalLineEnd,
                                final boolean bApplyQuotesToAll) throws IOException
  {
    final NonBlockingStringWriter aSW = new NonBlockingStringWriter ();
    try (final CSVWriter aWriter = new CSVWriter (aSW))
    {
      aWriter.setSeparatorChar (cSeparator)
             .setQuoteChar (cQuote)
             .setEscapeChar (cEscape)
             .setLineEnd (sLineEnd)
             .setAvoidFinalLineEnd (bAvoidFinalLineEnd);
      aWriter.writeAll (aLines, bApplyQuotesToAll);
      assertEquals (aLines.size (), aWriter.getWrittenLines ());
    }
    return aSW.getAsString ();
  }

  @SuppressWarnings ("resource")
  @NonNull
  private static CSVReader _createReader (@NonNull final String sCSV,
                                          final char cSeparator,
                                          final char cQuote,
                                          final char cEscape,
                                          final boolean bKeepCR)
  {
    return new CSVReader (new NonBlockingStringReader (sCSV), bKeepCR).setSeparatorChar (cSeparator)
                                                                      .setQuoteChar (cQuote)
                                                                      .setEscapeChar (cEscape);
  }

  @NonNull
  private static ICommonsList <ICommonsList <String>> _read (@NonNull final String sCSV,
                                                             final char cSeparator,
                                                             final char cQuote,
                                                             final char cEscape,
                                                             final boolean bKeepCR) throws IOException
  {
    try (final CSVReader aReader = _createReader (sCSV, cSeparator, cQuote, cEscape, bKeepCR))
    {
      return aReader.readAll ();
    }
  }

  private static ICommonsList <ICommonsList <String>> _writeAndRead (final List <List <String>> aLines,
                                                                     final char cSeparator,
                                                                     final boolean bApplyQuotesToAll) throws Exception
  {
    final NonBlockingStringWriter aSW = new NonBlockingStringWriter ();
    try (final CSVWriter aWriter = new CSVWriter (aSW))
    {
      aWriter.setSeparatorChar (cSeparator);
      aWriter.writeAll (aLines, bApplyQuotesToAll);
    }
    try (final CSVReader aReader = new CSVReader (new NonBlockingStringReader (aSW.getAsString ()), true))
    {
      aReader.setSeparatorChar (cSeparator);
      return aReader.readAll ();
    }
  }

  @Test
  public void testSingleEmptyFieldWithoutFinalLineEnd () throws IOException
  {
    final List <List <String>> aLines = List.of (List.of ("before"), List.of (""));
    final String sCSV = _write (aLines, ',', '"', '\\', "\n", true, false);
    assertEquals ("before\n\"\"", sCSV);
    assertEquals (aLines, _read (sCSV, ',', '"', '\\', true));

    final List <List <String>> aOnlyEmptyField = List.of (List.of (""));
    assertEquals ("''", _write (aOnlyEmptyField, ',', '\'', '\\', "\n", true, false));
    assertEquals ("\n", _write (aOnlyEmptyField, ',', '"', '\\', "\n", false, false));
    assertEquals ("",
                  _write (aOnlyEmptyField, ',', CSVWriter.NO_QUOTE_CHARACTER, '\\', "\n", true, false));
    assertEquals ("", _write (List.of (List.of ()), ',', '"', '\\', "\n", true, false));
  }

  @Test
  public void testWriteReadRoundTrip ()
  {
    new PropertyChecker ().setTries (1000)
                          .forAll (LINES,
                                   Generators.of (Character.valueOf (','),
                                                  Character.valueOf (';'),
                                                  Character.valueOf ('\t')),
                                   Generators.booleans (),
                                   (aLines, aSeparator, aApplyQuotesToAll) -> assertEquals (aLines,
                                                                                            _writeAndRead (aLines,
                                                                                                           aSeparator.charValue (),
                                                                                                           aApplyQuotesToAll.booleanValue ())));
  }

  /**
   * Round trip with other separator, quote and escape characters and with or without a final line
   * end. The fields contain all of these characters.
   */
  @Test
  public void testWriteReadRoundTripCustomCharacters ()
  {
    new PropertyChecker ().setTries (1000)
                          .forAll (_lines (FIELDS_ALL_SPECIAL),
                                   Generators.of (",;", ";\"", "|'", "\t'"),
                                   Generators.of (Character.valueOf ('\\'), Character.valueOf ('~')),
                                   Generators.booleans (),
                                   (aLines, sSepQuote, aEscape, aAvoidFinalLineEnd) -> {
                                     final char cSeparator = sSepQuote.charAt (0);
                                     final char cQuote = sSepQuote.charAt (1) == ';' ? '"' : sSepQuote.charAt (1);
                                     final char cEscape = aEscape.charValue ();
                                     final String sCSV = _write (aLines,
                                                                 cSeparator,
                                                                 cQuote,
                                                                 cEscape,
                                                                 "\n",
                                                                 aAvoidFinalLineEnd.booleanValue (),
                                                                 false);
                                     assertEquals (aLines, _read (sCSV, cSeparator, cQuote, cEscape, true));
                                   });
  }

  /**
   * Round trip with "\r\n" as line end. The reader must not keep carriage returns then, so the
   * fields contain none.
   */
  @Test
  public void testWriteReadRoundTripCRLF ()
  {
    final IGenerator <String> aFieldsWithoutCR = FIELDS.map (s -> s.replace ("\r", ""));
    new PropertyChecker ().forAll (_lines (aFieldsWithoutCR),
                                   Generators.booleans (),
                                   Generators.booleans (),
                                   (aLines, aAvoidFinalLineEnd, aApplyQuotesToAll) -> {
                                     final String sCSV = _write (aLines,
                                                                 CCSV.DEFAULT_SEPARATOR,
                                                                 CCSV.DEFAULT_QUOTE_CHARACTER,
                                                                 CCSV.DEFAULT_ESCAPE_CHARACTER,
                                                                 "\r\n",
                                                                 aAvoidFinalLineEnd.booleanValue (),
                                                                 aApplyQuotesToAll.booleanValue ());
                                     assertEquals (aLines,
                                                   _read (sCSV,
                                                          CCSV.DEFAULT_SEPARATOR,
                                                          CCSV.DEFAULT_QUOTE_CHARACTER,
                                                          CCSV.DEFAULT_ESCAPE_CHARACTER,
                                                          false));
                                   });
  }

  /**
   * A single written line without line breaks in the fields can be parsed with
   * {@link CSVParser#parseLine(String)} directly.
   */
  @Test
  public void testParseLineReadsWrittenLine ()
  {
    new PropertyChecker ().forAll (Generators.lists (FIELDS_SINGLE_LINE, 1, 6),
                                   Generators.booleans (),
                                   (aFields, aApplyQuotesToAll) -> {
                                     final String sCSV = _write (List.of (aFields),
                                                                 CCSV.DEFAULT_SEPARATOR,
                                                                 CCSV.DEFAULT_QUOTE_CHARACTER,
                                                                 CCSV.DEFAULT_ESCAPE_CHARACTER,
                                                                 "\n",
                                                                 true,
                                                                 aApplyQuotesToAll.booleanValue ());
                                     assertEquals (aFields, new CSVParser ().parseLine (sCSV));
                                   });
  }

  /**
   * Fields without special characters are written as they are, separated by the separator, unless
   * all fields are quoted.
   */
  @Test
  public void testWriterQuotesOnlyWhenNeeded ()
  {
    new PropertyChecker ().forAll (Generators.lists (Generators.strings ("ab \tx", 0, 10), 1, 6),
                                   Generators.booleans (),
                                   (aFields, aApplyQuotesToAll) -> {
                                     final String sCSV = _write (List.of (aFields),
                                                                 CCSV.DEFAULT_SEPARATOR,
                                                                 CCSV.DEFAULT_QUOTE_CHARACTER,
                                                                 CCSV.DEFAULT_ESCAPE_CHARACTER,
                                                                 "\n",
                                                                 false,
                                                                 aApplyQuotesToAll.booleanValue ());
                                     final String sQuote = aApplyQuotesToAll.booleanValue () ? "\"" : "";
                                     final StringBuilder aExpected = new StringBuilder ();
                                     boolean bFirst = true;
                                     for (final String sField : aFields)
                                     {
                                       if (bFirst)
                                         bFirst = false;
                                       else
                                         aExpected.append (CCSV.DEFAULT_SEPARATOR);
                                       aExpected.append (sQuote).append (sField).append (sQuote);
                                     }
                                     aExpected.append ('\n');
                                     assertEquals (aExpected.toString (), sCSV);
                                   });
  }

  /**
   * Skipping n physical lines gives the same records as reading everything and dropping the first n
   * records, as long as no field spans multiple lines.
   */
  @Test
  public void testSkipLines ()
  {
    new PropertyChecker ().forAll (_lines (FIELDS_SINGLE_LINE), Generators.ints (0, 8), (aLines, aSkip) -> {
      final String sCSV = _write (aLines,
                                  CCSV.DEFAULT_SEPARATOR,
                                  CCSV.DEFAULT_QUOTE_CHARACTER,
                                  CCSV.DEFAULT_ESCAPE_CHARACTER,
                                  "\n",
                                  false,
                                  false);
      try (final CSVReader aReader = new CSVReader (new NonBlockingStringReader (sCSV), true))
      {
        aReader.setSkipLines (aSkip.intValue ());
        assertEquals (aLines.subList (Math.min (aSkip.intValue (), aLines.size ()), aLines.size ()),
                      aReader.readAll ());
      }
    });
  }

  /**
   * Reading arbitrary CSV-like text either works or fails with an {@link IOException}, and the
   * {@link CSVIterator} returns the same records as {@link CSVReader#readAll()}.
   */
  @Test
  public void testReadArbitraryText ()
  {
    new PropertyChecker ().setTries (1000).forAll (CSV_LIKE_TEXT, Generators.booleans (), (sCSV, aKeepCR) -> {
      ICommonsList <ICommonsList <String>> aAll;
      try
      {
        aAll = _read (sCSV,
                      CCSV.DEFAULT_SEPARATOR,
                      CCSV.DEFAULT_QUOTE_CHARACTER,
                      CCSV.DEFAULT_ESCAPE_CHARACTER,
                      aKeepCR.booleanValue ());
      }
      catch (final IOException ex)
      {
        // expected for invalid input
        return;
      }
      assertNotNull (aAll);

      final ICommonsList <ICommonsList <String>> aIterated = new CommonsArrayList <> ();
      try (final CSVReader aReader = new CSVReader (new NonBlockingStringReader (sCSV), aKeepCR.booleanValue ()))
      {
        for (final ICommonsList <String> aLine : aReader)
          aIterated.add (aLine);
      }
      assertEquals (aAll, aIterated);
    });
  }

  /**
   * Parsing an arbitrary single line either works or fails with an {@link IOException}, and a
   * successful result is never empty.
   */
  @Test
  public void testParseArbitraryLine ()
  {
    new PropertyChecker ().setTries (1000).forAll (CSV_LIKE_TEXT.map (s -> s.replace ("\n", "")), sLine -> {
      try
      {
        final ICommonsList <String> aFields = new CSVParser ().parseLine (sLine);
        assertNotNull (aFields);
        assertFalse (aFields.isEmpty ());
      }
      catch (final IOException ex)
      {
        // expected for an unterminated quoted field
      }
    });
  }
}
