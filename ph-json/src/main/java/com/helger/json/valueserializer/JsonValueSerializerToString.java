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
package com.helger.json.valueserializer;

import java.io.IOException;
import java.io.Writer;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.tostring.ToStringGenerator;

/**
 * A {@link IJsonValueSerializer} implementation that uses "toString" to convert the object to a
 * {@link String}.
 *
 * @author Philip Helger
 */
@Immutable
public final class JsonValueSerializerToString implements IJsonValueSerializer
{
  private static final JsonValueSerializerToString INSTANCE = new JsonValueSerializerToString ();

  private JsonValueSerializerToString ()
  {}

  /**
   * @return The singleton instance. Never <code>null</code>.
   */
  @NonNull
  public static JsonValueSerializerToString getInstance ()
  {
    return INSTANCE;
  }

  /** {@inheritDoc} */
  public void appendAsJsonString (@Nullable final Object aValue,
                                  @NonNull @WillNotClose final Writer aWriter) throws IOException
  {
    ValueEnforcer.notNull (aWriter, "Writer");
    aWriter.write (String.valueOf (aValue));
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).getToString ();
  }
}
