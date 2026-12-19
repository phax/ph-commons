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
package com.helger.xml.microdom;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.tostring.ToStringGenerator;

/**
 * Default implementation of the {@link IMicroDocumentType} interface.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class MicroDocumentType extends AbstractMicroNode implements IMicroDocumentType
{
  public static final String NODE_NAME = "#doctype";

  private final String m_sQualifiedName;
  private final String m_sPublicID;
  private final String m_sSystemID;

  /**
   * Copy constructor.
   *
   * @param rhs
   *        The document type to copy from. May not be <code>null</code>.
   */
  public MicroDocumentType (@NonNull final IMicroDocumentType rhs)
  {
    this (rhs.getQualifiedName (), rhs.getPublicID (), rhs.getSystemID ());
  }

  /**
   * Constructor.
   *
   * @param sQualifiedName
   *        The qualified name. May neither be <code>null</code> nor empty.
   * @param sPublicID
   *        The public ID. May be <code>null</code>.
   * @param sSystemID
   *        The system ID. May be <code>null</code>.
   */
  public MicroDocumentType (@NonNull final String sQualifiedName,
                            @Nullable final String sPublicID,
                            @Nullable final String sSystemID)
  {
    ValueEnforcer.notEmpty (sQualifiedName, "QualifiedName");
    // publicID is null if an inline DTD is contained
    // systemID is also null if an inline DTD is contained

    m_sQualifiedName = sQualifiedName;
    m_sPublicID = sPublicID;
    m_sSystemID = sSystemID;
  }

  /** {@inheritDoc} */
  @NonNull
  public EMicroNodeType getType ()
  {
    return EMicroNodeType.DOCUMENT_TYPE;
  }

  /** {@inheritDoc} */
  @NonNull
  public String getNodeName ()
  {
    return NODE_NAME;
  }

  /** {@inheritDoc} */
  @NonNull
  public String getQualifiedName ()
  {
    return m_sQualifiedName;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getPublicID ()
  {
    return m_sPublicID;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getSystemID ()
  {
    return m_sSystemID;
  }

  /** {@inheritDoc} */
  @NonNull
  public IMicroDocumentType getClone ()
  {
    return new MicroDocumentType (this);
  }

  /** {@inheritDoc} */
  public boolean isEqualContent (@Nullable final IMicroNode o)
  {
    if (o == this)
      return true;
    if (o == null || !getClass ().equals (o.getClass ()))
      return false;
    final MicroDocumentType rhs = (MicroDocumentType) o;
    return m_sQualifiedName.equals (rhs.m_sQualifiedName) &&
           EqualsHelper.equals (m_sPublicID, rhs.m_sPublicID) &&
           EqualsHelper.equals (m_sSystemID, rhs.m_sSystemID);
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("QualifiedName", m_sQualifiedName)
                            .append ("PublicID", m_sPublicID)
                            .append ("SystemID", m_sSystemID)
                            .getToString ();
  }
}
