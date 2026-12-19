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
package com.helger.xml.serialize.write;

import java.util.Locale;
import java.util.Map;

import javax.xml.namespace.QName;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.hashcode.HashCodeGenerator;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Implementation of {@link IXMLIndentDeterminator} for real HTML. It uses the default indent and
 * align mode except for &lt;pre&gt; and &lt;code&gt; elements.
 *
 * @author Philip Helger
 */
@Immutable
public class XMLIndentDeterminatorHTML implements IXMLIndentDeterminator
{
  private static boolean _isPreOrCode (@NonNull final String sTagName)
  {
    final String sUCTagName = sTagName.toUpperCase (Locale.US);
    return sUCTagName.equals ("PRE") || sUCTagName.equals ("CODE");
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public EXMLSerializeIndent getIndentOuter (@Nullable final String sParentNamespaceURI,
                                             @Nullable final String sParentTagName,
                                             @Nullable final String sNamespaceURI,
                                             @NonNull final String sTagName,
                                             @Nullable final Map <QName, String> aAttrs,
                                             final boolean bHasChildren,
                                             @NonNull final EXMLSerializeIndent eDefaultIndent)
  {
    if (StringHelper.isNotEmpty (sParentTagName) && _isPreOrCode (sParentTagName))
    {
      // Don't indent or align
      return EXMLSerializeIndent.NONE;
    }

    // Always use the default
    return eDefaultIndent;
  }

  /**
   * {@inheritDoc}
   */
  @NonNull
  public EXMLSerializeIndent getIndentInner (@Nullable final String sParentNamespaceURI,
                                             @Nullable final String sParentTagName,
                                             @Nullable final String sNamespaceURI,
                                             @NonNull final String sTagName,
                                             @Nullable final Map <QName, String> aAttr,
                                             final boolean bHasChildren,
                                             @NonNull final EXMLSerializeIndent eDefaultIndent)
  {
    if (_isPreOrCode (sTagName))
    {
      // Don't indent or align
      return EXMLSerializeIndent.NONE;
    }

    // Always use the default
    return eDefaultIndent;
  }

  @Override
  public boolean equals (final Object o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    return true;
  }

  @Override
  public int hashCode ()
  {
    return new HashCodeGenerator (this).getHashCode ();
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).getToString ();
  }
}
