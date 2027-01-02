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

import java.io.OutputStream;
import java.io.Writer;
import java.util.Map;

import javax.xml.XMLConstants;
import javax.xml.namespace.NamespaceContext;
import javax.xml.namespace.QName;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.OverrideOnDemand;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.nonblocking.NonBlockingBufferedWriter;
import com.helger.base.io.stream.StreamHelper;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsHashMap;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsOrderedMap;
import com.helger.xml.XMLHelper;
import com.helger.xml.namespace.IIterableNamespaceContext;

/**
 * Abstract XML serializer implementation that works with IMicroNode and org.w3c.dom.Node objects.
 *
 * @author Philip Helger
 * @param <NODETYPE>
 *        The DOM node type to use
 */
@NotThreadSafe
public abstract class AbstractXMLSerializer <NODETYPE>
{
  /**
   * The prefix to be used for created namespace prefixes :) (e.g. for "ns0" or "ns1")
   */
  public static final String DEFAULT_NAMESPACE_PREFIX_PREFIX = "ns";

  private static final Logger LOGGER = LoggerFactory.getLogger (AbstractXMLSerializer.class);

  /**
   * Contains the XML namespace definitions for a single element.
   *
   * @author Philip Helger
   */
  @NotThreadSafe
  protected static final class NamespaceLevel
  {
    @SuppressWarnings ("hiding")
    private static final Logger LOGGER = LoggerFactory.getLogger (NamespaceLevel.class);
    private String m_sDefaultNamespaceURI;
    private ICommonsMap <String, String> m_aURL2PrefixMap;

    /**
     * Ctor
     */
    public NamespaceLevel ()
    {}

    /**
     * Get the URL matching a given namespace prefix in this level.
     *
     * @param sPrefix
     *        The prefix to be searched. If it is <code>null</code> the default namespace URL is
     *        returned.
     * @return <code>null</code> if the namespace mapping is not used or the URL otherwise.
     */
    @Nullable
    public String getNamespaceURIOfPrefix (@Nullable final String sPrefix)
    {
      if (StringHelper.isEmpty (sPrefix))
        return m_sDefaultNamespaceURI;

      if (m_aURL2PrefixMap != null)
        for (final Map.Entry <String, String> aEntry : m_aURL2PrefixMap.entrySet ())
          if (aEntry.getValue ().equals (sPrefix))
            return aEntry.getKey ();
      return null;
    }

    /**
     * Add a prefix to namespace URI mapping at this level.
     *
     * @param sPrefix
     *        The prefix to use. May be <code>null</code> or empty for the default namespace.
     * @param sNamespaceURI
     *        The namespace URI to map. May not be <code>null</code>.
     */
    public void addPrefixNamespaceMapping (@Nullable final String sPrefix, @NonNull final String sNamespaceURI)
    {
      if (LOGGER.isTraceEnabled ())
        LOGGER.trace ("Adding namespace mapping " + sPrefix + ":" + sNamespaceURI);

      // namespace prefix uniqueness check
      final String sExistingNamespaceURI = getNamespaceURIOfPrefix (sPrefix);
      if (sExistingNamespaceURI != null && !sExistingNamespaceURI.equals (sNamespaceURI))
        LOGGER.warn ("Overwriting namespace prefix '" +
                     sPrefix +
                     "' to use URL '" +
                     sNamespaceURI +
                     "' instead of '" +
                     sExistingNamespaceURI +
                     "'");
      if (StringHelper.isEmpty (sPrefix))
      {
        if (m_sDefaultNamespaceURI != null)
          LOGGER.warn ("Overwriting default namespace '" +
                       m_sDefaultNamespaceURI +
                       "' with namespace '" +
                       sNamespaceURI +
                       "'");
        m_sDefaultNamespaceURI = sNamespaceURI;
      }
      else
      {
        if (m_aURL2PrefixMap == null)
          m_aURL2PrefixMap = new CommonsHashMap <> ();
        m_aURL2PrefixMap.put (sNamespaceURI, sPrefix);
      }
    }

    /**
     * @return The default namespace URI of this level. May be <code>null</code>.
     */
    @Nullable
    public String getDefaultNamespaceURI ()
    {
      return m_sDefaultNamespaceURI;
    }

    /**
     * Get the prefix mapped to the specified namespace URI at this level.
     *
     * @param sNamespaceURI
     *        The namespace URI to look up. May not be <code>null</code>.
     * @return <code>null</code> if the namespace URI is the default or if no prefix is mapped.
     */
    @Nullable
    public String getPrefixOfNamespaceURI (@NonNull final String sNamespaceURI)
    {
      // is it the default?
      if (sNamespaceURI.equals (m_sDefaultNamespaceURI))
        return null;

      // Check in the map
      return m_aURL2PrefixMap == null ? null : m_aURL2PrefixMap.get (sNamespaceURI);
    }

    /**
     * @return The total number of namespace mappings at this level. Always &ge; 0.
     */
    @Nonnegative
    public int getNamespaceCount ()
    {
      return (m_sDefaultNamespaceURI == null ? 0 : 1) + (m_aURL2PrefixMap == null ? 0 : m_aURL2PrefixMap.size ());
    }

    /**
     * @return <code>true</code> if at least one namespace mapping exists at this level.
     */
    public boolean hasAnyNamespace ()
    {
      return m_sDefaultNamespaceURI != null || (m_aURL2PrefixMap != null && !m_aURL2PrefixMap.isEmpty ());
    }

    @Override
    public String toString ()
    {
      return new ToStringGenerator (this).append ("DefaultNSURI", m_sDefaultNamespaceURI)
                                         .append ("Url2prefix", m_aURL2PrefixMap)
                                         .getToString ();
    }
  }

  /**
   * Contains the hierarchy of XML namespaces within a document structure. Important: null namespace
   * URIs are different from empty namespace URIs!
   *
   * @author Philip Helger
   */
  @NotThreadSafe
  protected static final class NamespaceStack
  {
    private final ICommonsList <NamespaceLevel> m_aStack = new CommonsArrayList <> ();
    private final NamespaceContext m_aNamespaceCtx;

    /**
     * Constructor.
     *
     * @param aNamespaceCtx
     *        The namespace context to use. May not be <code>null</code>.
     */
    public NamespaceStack (@NonNull final NamespaceContext aNamespaceCtx)
    {
      m_aNamespaceCtx = aNamespaceCtx;
    }

    /**
     * Start a new namespace level.
     */
    public void push ()
    {
      final NamespaceLevel aNSL = new NamespaceLevel ();
      // add at front
      m_aStack.add (0, aNSL);
    }

    /**
     * Add a new prefix-namespace URI mapping at the current stack level
     *
     * @param sPrefix
     *        Prefix to use. May be <code>null</code>.
     * @param sNamespaceURI
     *        Namespace URI to use. May not be <code>null</code> but maybe empty. An empty namespace
     *        URI is only allowed for the default namespace, in which case it undeclares an outer
     *        default namespace (<code>xmlns=""</code>).
     */
    public void addNamespaceMapping (@Nullable final String sPrefix, @NonNull final String sNamespaceURI)
    {
      // Add the namespace to the current level
      m_aStack.getFirstOrNull ().addPrefixNamespaceMapping (sPrefix, sNamespaceURI);
    }

    /**
     * End the current namespace level.
     */
    public void pop ()
    {
      // remove at front
      m_aStack.removeFirstOrNull ();
    }

    /**
     * @return The current number of namespace levels on the stack. Always &ge; 0.
     */
    @Nonnegative
    public int size ()
    {
      return m_aStack.size ();
    }

    /**
     * @return The namespace URI that is currently active in the stack. May be <code>null</code> for
     *         no specific namespace. May be empty, if an outer default namespace was explicitly
     *         undeclared via <code>xmlns=""</code>.
     */
    @Nullable
    private String _getDefaultNamespaceURI ()
    {
      // iterate from front to end
      for (final NamespaceLevel aNSLevel : m_aStack)
      {
        final String sDefaultNamespaceURI = aNSLevel.getDefaultNamespaceURI ();
        // Note: an empty namespace URI is an explicit undeclaration and must
        // therefore shadow all outer default namespaces
        if (sDefaultNamespaceURI != null)
          return sDefaultNamespaceURI;
      }
      // no default namespace
      return null;
    }

    /**
     * Resolve the namespace URI a certain prefix is currently mapped to.
     *
     * @param sPrefix
     *        The prefix to resolve. May not be <code>null</code>. Pass in an empty string for the
     *        default namespace.
     * @return <code>null</code> if the prefix is not mapped.
     */
    @Nullable
    private String _getNamespaceURIOfPrefix (@NonNull final String sPrefix)
    {
      if (sPrefix.length () == 0)
        return _getDefaultNamespaceURI ();

      // find existing mapping (iterate current to root)
      for (final NamespaceLevel aNSLevel : m_aStack)
      {
        final String sNamespaceURI = aNSLevel.getNamespaceURIOfPrefix (sPrefix);
        if (sNamespaceURI != null)
          return sNamespaceURI;
      }
      return null;
    }

    /**
     * Resolve the given namespace URI to a prefix using the known namespaces of this stack.
     *
     * @param sNamespaceURI
     *        The namespace URI to resolve. May not be <code>null</code>. Pass in an empty string
     *        for an empty namespace URI!
     * @return <code>null</code> if no namespace prefix is required.
     */
    @Nullable
    public String getUsedPrefixOfNamespace (@NonNull final String sNamespaceURI)
    {
      ValueEnforcer.notNull (sNamespaceURI, "NamespaceURI");

      // find existing prefix (iterate current to root)
      for (final NamespaceLevel aNSLevel : m_aStack)
      {
        final String sPrefix = aNSLevel.getPrefixOfNamespaceURI (sNamespaceURI);
        if (sPrefix != null)
          return sPrefix;
      }
      // no matching prefix found
      return null;
    }

    private boolean _containsNoNamespace ()
    {
      return m_aStack.containsNone (NamespaceLevel::hasAnyNamespace);
    }

    /**
     * Check if the whole prefix is used somewhere in the stack.
     *
     * @param sPrefix
     *        The prefix to be checked
     * @return <code>true</code> if somewhere in the stack, the specified prefix is already used
     */
    private boolean _containsNoPrefix (@NonNull final String sPrefix)
    {
      // find existing prefix (iterate current to root)
      return m_aStack.containsNone (x -> x.getNamespaceURIOfPrefix (sPrefix) != null);
    }

    /**
     * Check if the passed namespace URI is mapped in the namespace context.
     *
     * @param sNamespaceURI
     *        The namespace URI to check. May not be <code>null</code>.
     * @return <code>null</code> if no namespace context mapping is present
     */
    @Nullable
    private String _getMappedPrefix (@NonNull final String sNamespaceURI)
    {
      ValueEnforcer.notNull (sNamespaceURI, "NamespaceURI");

      // If a mapping is defined, it always takes precedence over the default
      // namespace
      if (m_aNamespaceCtx != null)
      {
        // Is a mapping defined?
        final String sPrefix = m_aNamespaceCtx.getPrefix (sNamespaceURI);
        if (sPrefix != null)
          return sPrefix;
      }
      return null;
    }

    /**
     * Create a new unique namespace prefix that is never empty. This is needed for attributes,
     * because the default namespace never applies to attribute names.
     *
     * @return The created prefix. Neither <code>null</code> nor empty.
     */
    @NonNull
    @Nonempty
    private String _createUniqueNonEmptyPrefix ()
    {
      // find a unique prefix
      int nCount = 0;
      do
      {
        final String sNSPrefix = DEFAULT_NAMESPACE_PREFIX_PREFIX + nCount;
        if (_containsNoPrefix (sNSPrefix))
          return sNSPrefix;
        ++nCount;
      } while (true);
    }

    /**
     * Create a new unique namespace prefix.
     *
     * @return <code>null</code> or empty if the default namespace is available, the prefix
     *         otherwise.
     */
    @Nullable
    private String _createUniquePrefix ()
    {
      // Is the default namespace available?
      if (_containsNoNamespace ())
      {
        // Use the default namespace
        return null;
      }
      return _createUniqueNonEmptyPrefix ();
    }

    /**
     * Determine the namespace prefix to use for the specified element namespace URI.
     *
     * @param sNamespaceURI
     *        The namespace URI of the element. May not be <code>null</code>.
     * @param bIsRootElement
     *        <code>true</code> if this is the root element of the document.
     * @param aAttrMap
     *        The attribute map that receives potential xmlns attributes. May not be
     *        <code>null</code>.
     * @return <code>null</code> if no namespace prefix is required.
     */
    @Nullable
    public String getElementNamespacePrefixToUse (@NonNull final String sNamespaceURI,
                                                  final boolean bIsRootElement,
                                                  @NonNull final Map <QName, String> aAttrMap)
    {
      final String sDefaultNamespaceURI = StringHelper.getNotNull (_getDefaultNamespaceURI ());
      if (sNamespaceURI.equals (sDefaultNamespaceURI))
      {
        // It's the default namespace
        return null;
      }

      if (sNamespaceURI.length () == 0)
      {
        // The element is in no namespace, but a default namespace is currently
        // in scope. As a namespace prefix can never be bound to the empty
        // namespace URI in XML 1.0, the default namespace must be undeclared
        // instead - see https://www.w3.org/TR/xml-names/#nsc-NoPrefixUndecl
        aAttrMap.put (XMLHelper.getXMLNSAttrQName (null), "");
        addNamespaceMapping (null, "");
        return null;
      }

      // Check if an existing prefix is in use
      String sNSPrefix = getUsedPrefixOfNamespace (sNamespaceURI);

      // Do we need to create a prefix?
      if (sNSPrefix == null)
      {
        // Ensure to use the correct prefix (check if defined in namespace
        // context)
        sNSPrefix = _getMappedPrefix (sNamespaceURI);

        // Do not create a prefix for the root element
        if (sNSPrefix == null && !bIsRootElement)
          sNSPrefix = _createUniquePrefix ();

        // Add and remember the attribute
        aAttrMap.put (XMLHelper.getXMLNSAttrQName (sNSPrefix), sNamespaceURI);
        addNamespaceMapping (sNSPrefix, sNamespaceURI);
      }
      return sNSPrefix;
    }

    /**
     * Determine the namespace prefix to use for the specified attribute namespace URI.
     *
     * @param sNamespaceURI
     *        The namespace URI of the attribute. May not be <code>null</code>.
     * @param sName
     *        The local name of the attribute. May not be <code>null</code>.
     * @param sValue
     *        The value of the attribute. May not be <code>null</code>.
     * @param aAttrMap
     *        The attribute map that receives potential xmlns attributes. May not be
     *        <code>null</code>.
     * @return <code>null</code> if no namespace prefix is required.
     */
    @Nullable
    public String getAttributeNamespacePrefixToUse (@NonNull final String sNamespaceURI,
                                                    @NonNull final String sName,
                                                    @NonNull final String sValue,
                                                    @NonNull final Map <QName, String> aAttrMap)
    {
      // Note: the default namespace never applies to attribute names, so an
      // attribute in a namespace ALWAYS needs a prefix, and an attribute
      // without a namespace NEVER has one.
      // See https://www.w3.org/TR/xml-names/#defaulting
      if (sNamespaceURI.length () == 0)
      {
        // Don't create a namespace mapping for attributes without a namespace
        // URI
        return null;
      }
      String sNSPrefix = getUsedPrefixOfNamespace (sNamespaceURI);

      // Do we need to create a prefix?
      if (sNSPrefix == null)
      {
        if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals (sNamespaceURI))
        {
          // It is an "xmlns:xyz" attribute
          sNSPrefix = sName;
          // Don't emit "xmlns:xmlns"
          if (!XMLConstants.XMLNS_ATTRIBUTE.equals (sName))
          {
            // Add and remember the attribute
            aAttrMap.put (XMLHelper.getXMLNSAttrQName (sNSPrefix), sValue);
          }
          addNamespaceMapping (sNSPrefix, sValue);
        }
        else
        {
          // Ensure to use the correct prefix (namespace context)
          sNSPrefix = _getMappedPrefix (sNamespaceURI);

          // A namespaced attribute can never use the default namespace, so
          // always create a non-empty prefix
          if (StringHelper.isEmpty (sNSPrefix))
            sNSPrefix = _createUniqueNonEmptyPrefix ();

          // Don't emit "xmlns:xml"
          if (!XMLConstants.XML_NS_PREFIX.equals (sNSPrefix))
          {
            // Add and remember the attribute
            aAttrMap.put (XMLHelper.getXMLNSAttrQName (sNSPrefix), sNamespaceURI);
          }
          addNamespaceMapping (sNSPrefix, sNamespaceURI);
        }
      }
      return sNSPrefix;
    }

    /**
     * Ensure that the passed namespace prefix is bound to the passed namespace URI in the current
     * scope. If it is not, a respective namespace declaration is added to the provided attribute
     * map and is remembered in this stack. This is only needed if the existing namespace
     * declarations are used as-is, because in that case a source node may use a namespace prefix
     * for which no explicit declaration exists (e.g. because the node was created
     * programmatically).
     *
     * @param sPrefix
     *        The namespace prefix that is about to be emitted. May be <code>null</code> or empty
     *        for the default namespace.
     * @param sNamespaceURI
     *        The namespace URI the prefix must be bound to. May not be <code>null</code> but maybe
     *        empty.
     * @param aAttrMap
     *        The attribute map that receives potential xmlns attributes. May not be
     *        <code>null</code>.
     * @since 12.3.5
     */
    public void ensureNamespaceDeclaration (@Nullable final String sPrefix,
                                            @NonNull final String sNamespaceURI,
                                            @NonNull final Map <QName, String> aAttrMap)
    {
      // The "xml" prefix is implicitly bound and must never be declared
      if (XMLConstants.XML_NS_PREFIX.equals (sPrefix))
        return;

      final String sRealPrefix = StringHelper.getNotNull (sPrefix);
      final String sMappedNamespaceURI = StringHelper.getNotNull (_getNamespaceURIOfPrefix (sRealPrefix));
      if (!sMappedNamespaceURI.equals (sNamespaceURI))
      {
        // Not yet bound, or bound to a different namespace URI
        final String sNSPrefix = sRealPrefix.length () == 0 ? null : sRealPrefix;
        aAttrMap.put (XMLHelper.getXMLNSAttrQName (sNSPrefix), sNamespaceURI);
        addNamespaceMapping (sNSPrefix, sNamespaceURI);
      }
    }
  }

  /**
   * The serialization settings
   */
  protected final IXMLWriterSettings m_aSettings;

  /**
   * helper variable: current indentation.
   */
  protected final StringBuilder m_aIndent = new StringBuilder (32);

  /**
   * Current stack of namespaces.
   */
  protected final NamespaceStack m_aNSStack;

  private final ICommonsOrderedMap <String, String> m_aRootNSMap = new CommonsLinkedHashMap <> ();

  protected AbstractXMLSerializer (@NonNull final IXMLWriterSettings aSettings)
  {
    ValueEnforcer.notNull (aSettings, "Settings");
    m_aSettings = aSettings;

    final NamespaceContext aNC = aSettings.getNamespaceContext ();
    m_aNSStack = new NamespaceStack (aNC);
    if (aSettings.isPutNamespaceContextPrefixesInRoot ())
    {
      if (aNC instanceof final IIterableNamespaceContext aIterableNC)
      {
        // Put all on top-level
        for (final Map.Entry <String, String> aEntry : aIterableNC.getPrefixToNamespaceURIMap ().entrySet ())
        {
          final String sNSPrefix = aEntry.getKey ();
          final String sNamespaceURI = aEntry.getValue ();
          m_aRootNSMap.put (sNSPrefix, sNamespaceURI);
        }
      }
      else
        LOGGER.error ("XMLWriter settings has 'putNamespaceContextPrefixesInRoot' set to 'true', but the 'NamespaceContext' instance does not implement the 'IIterableNamespaceContext' interface. This functionality therefore does not work.");
    }
  }

  /**
   * @return The XML writer settings as provided in the constructor. Never <code>null</code>.
   */
  @NonNull
  public final IXMLWriterSettings getSettings ()
  {
    return m_aSettings;
  }

  /**
   * This method handles the case, if all namespace context entries should be emitted on the root
   * element.
   *
   * @param aAttrMap
   *        the attribute map to be filled. May not be <code>null</code>.
   */
  protected final void handlePutNamespaceContextPrefixInRoot (@NonNull final Map <QName, String> aAttrMap)
  {
    if (m_aSettings.isEmitNamespaces () &&
        m_aNSStack.size () == 1 &&
        m_aSettings.isPutNamespaceContextPrefixesInRoot ())
    {
      // The only place where the namespace context prefixes are added to the
      // root element
      for (final Map.Entry <String, String> aEntry : m_aRootNSMap.entrySet ())
      {
        aAttrMap.put (XMLHelper.getXMLNSAttrQName (aEntry.getKey ()), aEntry.getValue ());
        m_aNSStack.addNamespaceMapping (aEntry.getKey (), aEntry.getValue ());
      }
    }
  }

  protected abstract void emitNode (@NonNull final XMLEmitter aXMLWriter,
                                    @Nullable final NODETYPE aParentNode,
                                    @Nullable final NODETYPE aPrevSibling,
                                    @NonNull final NODETYPE aNode,
                                    @Nullable final NODETYPE aNextSibling);

  @NonNull
  @OverrideOnDemand
  protected XMLEmitter createXMLEmitter (@NonNull @WillNotClose final Writer aWriter,
                                         @NonNull final IXMLWriterSettings aSettings)
  {
    return new XMLEmitter (aWriter, aSettings);
  }

  /**
   * Write the specified node using the given {@link XMLEmitter}.
   *
   * @param aNode
   *        The node to write. May not be <code>null</code>.
   * @param aXMLEmitter
   *        The XML emitter to write to. May not be <code>null</code>.
   */
  public final void write (@NonNull final NODETYPE aNode, @NonNull final XMLEmitter aXMLEmitter)
  {
    ValueEnforcer.notNull (aNode, "Node");
    ValueEnforcer.notNull (aXMLEmitter, "XMLEmitter");

    // No parent node
    // No previous and no next sibling
    emitNode (aXMLEmitter, null, null, aNode, null);
  }

  /**
   * Write the specified node to the specified {@link OutputStream}.
   *
   * @param aNode
   *        The node to write. May not be <code>null</code>.
   * @param aOS
   *        The stream to serialize onto. May not be <code>null</code>.
   */
  public final void write (@NonNull final NODETYPE aNode, @NonNull @WillNotClose final OutputStream aOS)
  {
    ValueEnforcer.notNull (aNode, "Node");
    ValueEnforcer.notNull (aOS, "OutputStream");

    // Create a writer for the passed output stream
    final NonBlockingBufferedWriter aWriter = new NonBlockingBufferedWriter (StreamHelper.createWriter (aOS,
                                                                                                        m_aSettings.getCharset ()));
    // Inside the other write method, the writer must be flushed!
    write (aNode, aWriter);
    // Do not close the writer!
  }

  /**
   * Write the specified node to the specified {@link Writer}.
   *
   * @param aNode
   *        The node to write. May not be <code>null</code>.
   * @param aWriter
   *        The writer to serialize onto. May not be <code>null</code>.
   */
  public final void write (@NonNull final NODETYPE aNode, @NonNull @WillNotClose final Writer aWriter)
  {
    ValueEnforcer.notNull (aNode, "Node");
    final XMLEmitter aXMLWriter = createXMLEmitter (aWriter, m_aSettings);
    // No parent node
    // No previous and no next sibling
    emitNode (aXMLWriter, null, null, aNode, null);
    // Flush is important for Writer!
    StreamHelper.flush (aWriter);
  }

  @Override
  public String toString ()
  {
    return new ToStringGenerator (this).append ("Settings", m_aSettings)
                                       .append ("Indent", m_aIndent.toString ())
                                       .append ("NamespaceStack", m_aNSStack)
                                       .getToString ();
  }
}
