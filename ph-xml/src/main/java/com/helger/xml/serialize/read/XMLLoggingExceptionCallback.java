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
package com.helger.xml.serialize.read;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.style.OverrideOnDemand;
import com.helger.diagnostics.callback.exception.LoggingExceptionCallback;
import com.helger.diagnostics.error.level.EErrorLevel;
import com.helger.diagnostics.error.level.IErrorLevel;
import com.helger.xml.sax.AbstractSAXErrorHandler;

/**
 * A special version of the {@link LoggingExceptionCallback} that handles the most common XML
 * exceptions in a nice way :)
 *
 * @author Philip Helger
 */
@ThreadSafe
public class XMLLoggingExceptionCallback extends LoggingExceptionCallback
{
  /**
   * Default constructor using the default error level.
   */
  public XMLLoggingExceptionCallback ()
  {}

  /**
   * Constructor with a custom error level.
   *
   * @param aErrorLevel
   *        The error level to use. May not be <code>null</code>.
   */
  public XMLLoggingExceptionCallback (@NonNull final IErrorLevel aErrorLevel)
  {
    setErrorLevel (aErrorLevel);
  }

  @Override
  @NonNull
  @Nonempty
  @OverrideOnDemand
  protected String getLogMessage (@Nullable final Throwable t)
  {
    if (t instanceof final SAXParseException ex)
    {
      return AbstractSAXErrorHandler.getSaxParseError (EErrorLevel.ERROR, ex).getAsString (Locale.ROOT);
    }
    if (t instanceof SAXException)
    {
      return "Error parsing XML document";
    }
    if (t instanceof UnknownHostException)
    {
      // Must be checked before IOException because it is an IOException
      // Caught if entity resolver failed
      return "Failed to resolve entity host: " + t.getMessage ();
    }
    if (t instanceof IOException)
    {
      return "Error reading XML document: " + t.getMessage ();
    }
    return super.getLogMessage (t);
  }

  @Override
  protected boolean isLogException (@Nullable final Throwable t)
  {
    if (t instanceof UnknownHostException)
      return false;
    return super.isLogException (t);
  }
}
