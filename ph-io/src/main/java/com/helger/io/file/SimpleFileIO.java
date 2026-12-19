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
package com.helger.io.file;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.style.PresentForCodeCoverage;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.io.nonblocking.NonBlockingBufferedReader;
import com.helger.base.io.stream.StreamHelper;
import com.helger.base.state.ESuccess;
import com.helger.collection.commons.ICommonsList;
import com.helger.io.stream.StreamHelperExt;

/**
 * All kind of file handling stuff. For other operations, please see {@link FileOperations} class or
 * the instance based {@link FileOperationManager} class.
 *
 * @author Philip Helger
 */
@Immutable
public final class SimpleFileIO
{
  @PresentForCodeCoverage
  private static final SimpleFileIO INSTANCE = new SimpleFileIO ();

  private SimpleFileIO ()
  {}

  /**
   * Get the content of the file as a byte array.
   *
   * @param aFile
   *        The file to read. May be <code>null</code>.
   * @return <code>null</code> if the passed file is <code>null</code> or if the passed file does
   *         not exist.
   */
  public static byte @Nullable [] getAllFileBytes (@Nullable final File aFile)
  {
    return aFile == null ? null : StreamHelper.getAllBytes (FileHelper.getInputStream (aFile));
  }

  /**
   * Get the content of the file as a byte array.
   *
   * @param aPath
   *        The path to read. May be <code>null</code>.
   * @return <code>null</code> if the passed path is <code>null</code>.
   * @throws UncheckedIOException
   *         if an I/O error occurs reading from the path
   */
  public static byte @Nullable [] getAllFileBytes (@Nullable final Path aPath)
  {
    try
    {
      return aPath == null ? null : Files.readAllBytes (aPath);
    }
    catch (final IOException ex)
    {
      throw new UncheckedIOException (ex);
    }
  }

  /**
   * Read all lines from a file. This method ensures that the file is closed when all bytes have
   * been read or an I/O error, or other runtime exception, is thrown. Bytes from the file are
   * decoded into characters using the specified charset.
   * <p>
   * This method recognizes the following as line terminators:
   * <ul>
   * <li><code>&#92;u000D</code> followed by <code>&#92;u000A</code>, CARRIAGE RETURN followed by
   * LINE FEED</li>
   * <li><code>&#92;u000A</code>, LINE FEED</li>
   * <li><code>&#92;u000D</code>, CARRIAGE RETURN</li>
   * </ul>
   * <p>
   * Additional Unicode line terminators may be recognized in future releases.
   * <p>
   * Note that this method is intended for simple cases where it is convenient to read all lines in
   * a single operation. It is not intended for reading in large files.
   *
   * @param aPath
   *        the path to the file
   * @param aCharset
   *        the charset to use for decoding
   * @return the lines from the file as a {@code List}; whether the {@code
   *          List} is modifiable or not is implementation dependent and therefore not specified
   * @throws IOException
   *         if an I/O error occurs reading from the file or a malformed or unmappable byte sequence
   *         is read
   */
  @NonNull
  public static List <String> readAllLines (@NonNull final Path aPath,
                                            @NonNull final Charset aCharset) throws IOException
  {
    try (NonBlockingBufferedReader reader = PathHelper.getBufferedReader (aPath, aCharset))
    {
      final List <String> result = new ArrayList <> ();
      for (;;)
      {
        final String line = reader.readLine ();
        if (line == null)
          break;
        result.add (line);
      }
      return result;
    }
  }

  /**
   * Get the content of the passed file as a string using the system line separator. Note: the last
   * line does not end with the passed line separator.
   *
   * @param aFile
   *        The file to read. May be <code>null</code>.
   * @param aCharset
   *        The character set to use. May not be <code>null</code>.
   * @return <code>null</code> if the file does not exist, the content otherwise.
   */
  @Nullable
  public static String getFileAsString (@Nullable final File aFile, @NonNull final Charset aCharset)
  {
    return aFile == null ? null : StreamHelper.getAllBytesAsString (FileHelper.getInputStream (aFile), aCharset);
  }

  /**
   * Get the content of the passed file as a list of lines, whereas each line does not contain a
   * separator.
   *
   * @param aFile
   *        The file to read. May be <code>null</code>.
   * @param aCharset
   *        The character set to use. May not be <code>null</code>.
   * @return <code>null</code> if the file does not exist, the content otherwise.
   */
  @Nullable
  @ReturnsMutableCopy
  public static ICommonsList <String> getAllFileLines (@Nullable final File aFile, @NonNull final Charset aCharset)
  {
    return aFile == null ? null : StreamHelperExt.readStreamLines (FileHelper.getInputStream (aFile), aCharset);
  }

  /**
   * Get the content of the passed file as a list of lines, whereas each line does not contain a
   * separator.
   *
   * @param aFile
   *        The file to read. May be <code>null</code>.
   * @param aCharset
   *        The character set to use. May not be <code>null</code>.
   * @param aTargetList
   *        The target list to be filled. May not be <code>null</code>.
   */
  public static void readFileLines (@Nullable final File aFile,
                                    @NonNull final Charset aCharset,
                                    @NonNull final List <String> aTargetList)
  {
    if (aFile != null)
      StreamHelperExt.readStreamLines (FileHelper.getInputStream (aFile), aCharset, aTargetList);
  }

  /**
   * Get the content of the passed file as a list of lines, whereas each line does not contain a
   * separator.
   *
   * @param aFile
   *        The file to read. May be <code>null</code>.
   * @param aCharset
   *        The character set to use. May not be <code>null</code>.
   * @param aConsumer
   *        The consumer to be invoked for each line. May not be <code>null</code>.
   */
  public static void readFileLines (@Nullable final File aFile,
                                    @NonNull final Charset aCharset,
                                    @NonNull final Consumer <? super String> aConsumer)
  {
    if (aFile != null)
      StreamHelperExt.readStreamLines (FileHelper.getInputStream (aFile), aCharset, aConsumer);
  }

  /**
   * Write the passed byte array to the specified file.
   *
   * @param aFile
   *        The file to write to. May not be <code>null</code>.
   * @param aContent
   *        The content to write. May not be <code>null</code>.
   * @return {@link ESuccess#SUCCESS} if the file was written successfully, {@link ESuccess#FAILURE}
   *         otherwise.
   */
  @NonNull
  public static ESuccess writeFile (@NonNull final File aFile, final byte @NonNull [] aContent)
  {
    final OutputStream aFOS = FileHelper.getOutputStream (aFile);
    return aFOS == null ? ESuccess.FAILURE : StreamHelper.writeStream (aFOS, aContent);
  }

  /**
   * Write a portion of the passed byte array to the specified file.
   *
   * @param aFile
   *        The file to write to. May not be <code>null</code>.
   * @param aContent
   *        The content to write. May not be <code>null</code>.
   * @param nOffset
   *        The offset in the byte array to start writing from. Must be &ge; 0.
   * @param nLength
   *        The number of bytes to write. Must be &ge; 0.
   * @return {@link ESuccess#SUCCESS} if the file was written successfully, {@link ESuccess#FAILURE}
   *         otherwise.
   */
  @NonNull
  public static ESuccess writeFile (@NonNull final File aFile,
                                    final byte @NonNull [] aContent,
                                    @Nonnegative final int nOffset,
                                    @Nonnegative final int nLength)
  {
    final OutputStream aFOS = FileHelper.getOutputStream (aFile);
    return aFOS == null ? ESuccess.FAILURE : StreamHelper.writeStream (aFOS, aContent, nOffset, nLength);
  }

  /**
   * Write the passed string to the specified file using the given charset.
   *
   * @param aFile
   *        The file to write to. May not be <code>null</code>.
   * @param sContent
   *        The string content to write. May not be <code>null</code>.
   * @param aCharset
   *        The character set to use. May not be <code>null</code>.
   * @return {@link ESuccess#SUCCESS} if the file was written successfully, {@link ESuccess#FAILURE}
   *         otherwise.
   */
  @NonNull
  public static ESuccess writeFile (@NonNull final File aFile,
                                    @NonNull final String sContent,
                                    @NonNull final Charset aCharset)
  {
    final OutputStream aFOS = FileHelper.getOutputStream (aFile);
    return aFOS == null ? ESuccess.FAILURE : StreamHelper.writeStream (aFOS, sContent, aCharset);
  }
}
