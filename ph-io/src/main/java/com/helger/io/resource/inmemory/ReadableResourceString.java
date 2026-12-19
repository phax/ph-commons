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
package com.helger.io.resource.inmemory;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.string.StringHelper;
import com.helger.io.resource.IReadableResource;

/**
 * An in-memory {@link IReadableResource} based on a {@link String} which is converted to a byte
 * array with the provided charset.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public class ReadableResourceString extends ReadableResourceByteArray
{
  /**
   * Constructor with automatic resource ID.
   *
   * @param sString
   *        The string content. May not be <code>null</code>.
   * @param aCharset
   *        The charset to use for converting the string to bytes. May not be <code>null</code>.
   */
  public ReadableResourceString (@NonNull final String sString, @NonNull final Charset aCharset)
  {
    this (null, sString, aCharset);
  }

  /**
   * Constructor with explicit resource ID.
   *
   * @param sResourceID
   *        The resource ID. May be <code>null</code>.
   * @param sString
   *        The string content. May not be <code>null</code>.
   * @param aCharset
   *        The charset to use for converting the string to bytes. May not be <code>null</code>.
   */
  public ReadableResourceString (@Nullable final String sResourceID,
                                 @NonNull final String sString,
                                 @NonNull final Charset aCharset)
  {
    // No copy needed
    super (StringHelper.isNotEmpty (sResourceID) ? sResourceID
                                                 : "string-" + sString.length () + "-" + sString.hashCode (),
           sString.getBytes (aCharset),
           false);
  }

  /**
   * Factory method to create a UTF-8 encoded readable resource string.
   *
   * @param sString
   *        The string content. May not be <code>null</code>.
   * @return A new {@link ReadableResourceString} instance. Never <code>null</code>.
   */
  @NonNull
  public static ReadableResourceString utf8 (@NonNull final String sString)
  {
    return new ReadableResourceString (sString, StandardCharsets.UTF_8);
  }

  /**
   * Factory method to create a UTF-8 encoded readable resource string with a custom resource ID.
   *
   * @param sResourceID
   *        The resource ID. May be <code>null</code>.
   * @param sString
   *        The string content. May not be <code>null</code>.
   * @return A new {@link ReadableResourceString} instance. Never <code>null</code>.
   */
  @NonNull
  public static ReadableResourceString utf8 (@Nullable final String sResourceID, @NonNull final String sString)
  {
    return new ReadableResourceString (sResourceID, sString, StandardCharsets.UTF_8);
  }
}
