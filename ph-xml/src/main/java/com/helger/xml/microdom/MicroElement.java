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

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsImmutableObject;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.debug.GlobalDebug;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.functional.ITriConsumer;
import com.helger.base.state.EChange;
import com.helger.base.state.EContinue;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.base.wrapper.Wrapper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsOrderedMap;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.typeconvert.impl.TypeConverter;
import com.helger.xml.CXML;
import com.helger.xml.CXMLRegEx;

/**
 * Default implementation of the {@link IMicroElement} interface.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class MicroElement extends AbstractMicroNodeWithChildren implements IMicroElement
{
  private static final Logger LOGGER = LoggerFactory.getLogger (MicroElement.class);

  private String m_sNamespaceURI;
  private final String m_sTagName;
  private ICommonsOrderedMap <IMicroQName, MicroAttribute> m_aAttrs;

  /**
   * Constructor for an element without a namespace URI.
   *
   * @param sTagName
   *        The tag name of the element. May neither be <code>null</code> nor empty.
   */
  public MicroElement (@NonNull @Nonempty final String sTagName)
  {
    this (null, sTagName);
  }

  /**
   * Constructor with a namespace URI and a tag name.
   *
   * @param sNamespaceURI
   *        The namespace URI to use. May be <code>null</code>.
   * @param sTagName
   *        The tag name of the element. May neither be <code>null</code> nor empty. If a namespace
   *        prefix is contained, it will be stripped.
   */
  public MicroElement (@Nullable final String sNamespaceURI, @NonNull @Nonempty final String sTagName)
  {
    ValueEnforcer.notEmpty (sTagName, "TagName");
    m_sNamespaceURI = sNamespaceURI;

    // Store only the local name (cut the prefix) if a namespace is present
    final int nPrefixEnd = sNamespaceURI != null ? sTagName.indexOf (CXML.XML_PREFIX_NAMESPACE_SEP) : -1;
    if (nPrefixEnd == -1)
      m_sTagName = sTagName;
    else
    {
      // Cut the prefix
      LOGGER.warn ("Removing micro element namespace prefix '" +
                   sTagName.substring (0, nPrefixEnd) +
                   "' from tag name '" +
                   sTagName +
                   "'");
      m_sTagName = sTagName.substring (nPrefixEnd + 1);
    }
    // Only for the debug version, as this slows things down heavily
    if (GlobalDebug.isDebugMode ())
      if (!CXMLRegEx.PATTERN_NAME_QUICK.matcher (m_sTagName).matches ())
        if (!CXMLRegEx.PATTERN_NAME.matcher (m_sTagName).matches ())
          throw new IllegalArgumentException ("The micro element tag name '" +
                                              m_sTagName +
                                              "' is not a valid element name!");
  }

  /** {@inheritDoc} */
  @NonNull
  public EMicroNodeType getType ()
  {
    return EMicroNodeType.ELEMENT;
  }

  /** {@inheritDoc} */
  @NonNull
  @Nonempty
  public String getNodeName ()
  {
    return getTagName ();
  }

  /** {@inheritDoc} */
  public boolean hasAttributes ()
  {
    return m_aAttrs != null && m_aAttrs.isNotEmpty ();
  }

  /** {@inheritDoc} */
  public boolean hasNoAttributes ()
  {
    return m_aAttrs == null || m_aAttrs.isEmpty ();
  }

  /** {@inheritDoc} */
  @Nonnegative
  public int getAttributeCount ()
  {
    return m_aAttrs == null ? 0 : m_aAttrs.size ();
  }

  /** {@inheritDoc} */
  @Nullable
  @ReturnsImmutableObject
  public Iterable <MicroAttribute> getAttributeObjs ()
  {
    if (hasNoAttributes ())
      return null;
    return m_aAttrs.values ();
  }

  /** {@inheritDoc} */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsList <MicroAttribute> getAllAttributeObjs ()
  {
    if (hasNoAttributes ())
      return null;
    return m_aAttrs.copyOfValues ();
  }

  /** {@inheritDoc} */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsOrderedMap <IMicroQName, String> getAllQAttributes ()
  {
    if (hasNoAttributes ())
      return null;
    return new CommonsLinkedHashMap <> (m_aAttrs.values (),
                                        IMicroAttribute::getAttributeQName,
                                        IMicroAttribute::getAttributeValue);
  }

  /** {@inheritDoc} */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsOrderedSet <IMicroQName> getAllAttributeQNames ()
  {
    if (hasNoAttributes ())
      return null;
    return m_aAttrs.copyOfKeySet ();
  }

  /** {@inheritDoc} */
  public void forAllAttributes (@NonNull final Consumer <? super IMicroAttribute> aConsumer)
  {
    ValueEnforcer.notNull (aConsumer, "Consumer");
    if (m_aAttrs != null)
      m_aAttrs.forEachValue (aConsumer);
  }

  /** {@inheritDoc} */
  public void forAllAttributes (@NonNull final BiConsumer <? super IMicroQName, ? super String> aConsumer)
  {
    ValueEnforcer.notNull (aConsumer, "Consumer");
    if (m_aAttrs != null)
      m_aAttrs.forEachValue (a -> aConsumer.accept (a.getAttributeQName (), a.getAttributeValue ()));
  }

  /** {@inheritDoc} */
  public void forAllAttributes (@NonNull final ITriConsumer <? super String, ? super String, ? super String> aConsumer)
  {
    ValueEnforcer.notNull (aConsumer, "Consumer");
    if (m_aAttrs != null)
      m_aAttrs.forEachValue (x -> aConsumer.accept (x.getNamespaceURI (),
                                                    x.getAttributeName (),
                                                    x.getAttributeValue ()));
  }

  /** {@inheritDoc} */
  @Nullable
  public MicroAttribute getAttributeObj (@Nullable final IMicroQName aQName)
  {
    return aQName == null || m_aAttrs == null ? null : m_aAttrs.get (aQName);
  }

  @Nullable
  private static <DSTTYPE> DSTTYPE _getConvertedToType (@Nullable final String sAttrValue,
                                                        @NonNull final Class <DSTTYPE> aDstClass)
  {
    // Avoid having a conversion issue with empty strings!
    if (StringHelper.isEmpty (sAttrValue))
      return null;
    // throws TypeConverterException if nothing can be converted
    return TypeConverter.convert (sAttrValue, aDstClass);
  }

  /** {@inheritDoc} */
  @Nullable
  public <DSTTYPE> DSTTYPE getAttributeValueWithConversion (@Nullable final IMicroQName aAttrName,
                                                            @NonNull final Class <DSTTYPE> aDstClass)
  {
    ValueEnforcer.notNull (aDstClass, "DstClass");
    final String sAttrValue = getAttributeValue (aAttrName);
    return _getConvertedToType (sAttrValue, aDstClass);
  }

  /** {@inheritDoc} */
  public boolean hasAttribute (@Nullable final IMicroQName aAttrName)
  {
    return m_aAttrs != null && aAttrName != null && m_aAttrs.containsKey (aAttrName);
  }

  /** {@inheritDoc} */
  @NonNull
  public EChange removeAttribute (@Nullable final IMicroQName aAttrName)
  {
    if (m_aAttrs == null || aAttrName == null)
      return EChange.UNCHANGED;
    return m_aAttrs.removeObject (aAttrName);
  }

  /** {@inheritDoc} */
  @NonNull
  public MicroElement setAttribute (@NonNull final IMicroQName aAttrName, @Nullable final String sAttrValue)
  {
    ValueEnforcer.notNull (aAttrName, "AttrName");
    if (sAttrValue != null)
    {
      if (m_aAttrs == null)
        m_aAttrs = new CommonsLinkedHashMap <> ();
      m_aAttrs.put (aAttrName, new MicroAttribute (aAttrName, sAttrValue));
    }
    else
      removeAttribute (aAttrName);
    return this;
  }

  /** {@inheritDoc} */
  @NonNull
  public EChange removeAllAttributes ()
  {
    if (m_aAttrs == null)
      return EChange.UNCHANGED;
    return m_aAttrs.removeAll ();
  }

  /** {@inheritDoc} */
  @Nullable
  public String getNamespaceURI ()
  {
    return m_sNamespaceURI;
  }

  /** {@inheritDoc} */
  @NonNull
  public EChange setNamespaceURI (@Nullable final String sNamespaceURI)
  {
    final Object aObj1 = m_sNamespaceURI;
    if (EqualsHelper.equals (aObj1, sNamespaceURI))
      return EChange.UNCHANGED;
    m_sNamespaceURI = sNamespaceURI;
    return EChange.CHANGED;
  }

  /** {@inheritDoc} */
  @Nullable
  public String getLocalName ()
  {
    return m_sNamespaceURI == null ? null : m_sTagName;
  }

  /** {@inheritDoc} */
  @NonNull
  public String getTagName ()
  {
    return m_sTagName;
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <IMicroElement> getAllChildElementsRecursive ()
  {
    final ICommonsList <IMicroElement> ret = new CommonsArrayList <> ();
    _forAllChildElements (this, null, aChildElement -> {
      ret.add (aChildElement);
      ret.addAll (aChildElement.getAllChildElementsRecursive ());
    });
    return ret;
  }

  private static boolean _containsChildElementRecursive (@NonNull final IMicroNode aStartNode,
                                                         @Nullable final Predicate <? super IMicroElement> aFilter)
  {
    return aStartNode.containsAnyChild (x -> {
      if (x.isElement ())
      {
        final IMicroElement aChildElement = (IMicroElement) x;
        if (aFilter == null || aFilter.test (aChildElement))
          return true;
      }
      else
        if (x.isContainer ())
        {
          if (_containsChildElementRecursive (x, aFilter))
            return true;
        }
      return false;
    });
  }

  /** {@inheritDoc} */
  public boolean containsAnyChildElement (@Nullable final Predicate <? super IMicroElement> aFilter)
  {
    return _containsChildElementRecursive (this, aFilter);
  }

  @NonNull
  private static EContinue _forAllChildElementsBreakable (@NonNull final IMicroNode aStartNode,
                                                          @Nullable final Predicate <? super IMicroElement> aFilter,
                                                          @NonNull final Function <? super IMicroElement, EContinue> aConsumer)
  {
    return aStartNode.forAllChildrenBreakable (x -> {
      if (x.isElement ())
      {
        final IMicroElement aChildElement = (IMicroElement) x;
        if (aFilter == null || aFilter.test (aChildElement))
          if (aConsumer.apply (aChildElement).isBreak ())
            return EContinue.BREAK;
      }
      else
        if (x.isContainer ())
          if (_forAllChildElementsBreakable (x, aFilter, aConsumer).isBreak ())
            return EContinue.BREAK;
      return EContinue.CONTINUE;
    });
  }

  private static IMicroElement _findFirstChildElement (@NonNull final IMicroNode aStartNode,
                                                       @Nullable final Predicate <? super IMicroElement> aFilter)
  {
    final Wrapper <IMicroElement> ret = Wrapper.empty ();
    _forAllChildElementsBreakable (aStartNode, aFilter, x -> {
      assert ret.isNotSet ();
      ret.set (x);
      return EContinue.BREAK;
    });
    return ret.get ();
  }

  /** {@inheritDoc} */
  @Nullable
  public IMicroElement getFirstChildElement (@Nullable final Predicate <? super IMicroElement> aFilter)
  {
    return _findFirstChildElement (this, aFilter);
  }

  private static void _forAllChildElements (@NonNull final IMicroNode aStartNode,
                                            @Nullable final Predicate <? super IMicroElement> aFilter,
                                            @NonNull final Consumer <? super IMicroElement> aConsumer)
  {
    aStartNode.forAllChildren (aChildNode -> {
      if (aChildNode.isElement ())
      {
        final IMicroElement aChildElement = (IMicroElement) aChildNode;
        if (aFilter == null || aFilter.test (aChildElement))
          aConsumer.accept (aChildElement);
      }
      else
        if (aChildNode.isContainer ())
          _forAllChildElements (aChildNode, aFilter, aConsumer);
    });
  }

  /** {@inheritDoc} */
  public void forAllChildElements (@Nullable final Predicate <? super IMicroElement> aFilter,
                                   @NonNull final Consumer <? super IMicroElement> aConsumer)
  {
    ValueEnforcer.notNull (aConsumer, "Consumer");
    _forAllChildElements (this, aFilter, aConsumer);
  }

  /** {@inheritDoc} */
  @NonNull
  public EContinue forAllChildElementsBreakable (@Nullable final Predicate <? super IMicroElement> aFilter,
                                                 @NonNull final Function <? super IMicroElement, EContinue> aConsumer)
  {
    ValueEnforcer.notNull (aConsumer, "Consumer");
    return _forAllChildElementsBreakable (this, aFilter, aConsumer);
  }

  /** {@inheritDoc} */
  @NonNull
  public IMicroElement getClone ()
  {
    final MicroElement ret = new MicroElement (m_sNamespaceURI, m_sTagName);

    // Copy attributes
    if (m_aAttrs != null)
      ret.m_aAttrs = new CommonsLinkedHashMap <> (m_aAttrs);

    // Deep clone all child nodes
    forAllChildren (aChildNode -> ret.addChild (aChildNode.getClone ()));
    return ret;
  }

  @Override
  public boolean isEqualContent (@Nullable final IMicroNode o)
  {
    if (o == this)
      return true;
    if (!super.isEqualContent (o))
      return false;
    final MicroElement rhs = (MicroElement) o;
    final Object aObj1 = m_sNamespaceURI;
    final Object aObj11 = m_aAttrs;
    return EqualsHelper.equals (aObj1, rhs.m_sNamespaceURI) &&
           m_sTagName.equals (rhs.m_sTagName) &&
           EqualsHelper.equals (aObj11, rhs.m_aAttrs);
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .appendIfNotNull ("Namespace", m_sNamespaceURI)
                            .append ("Tagname", m_sTagName)
                            .appendIfNotNull ("Attrs", m_aAttrs)
                            .getToString ();
  }
}
