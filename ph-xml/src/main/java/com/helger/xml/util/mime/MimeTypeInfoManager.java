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
package com.helger.xml.util.mime;

import java.io.File;
import java.util.Comparator;
import java.util.Locale;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.Singleton;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.VisibleForTesting;
import com.helger.base.concurrent.SimpleReadWriteLock;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.state.EChange;
import com.helger.base.string.StringHelper;
import com.helger.collection.CollectionHelper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsLinkedHashSet;
import com.helger.collection.commons.CommonsTreeMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsOrderedSet;
import com.helger.collection.commons.ICommonsSet;
import com.helger.io.file.FilenameHelper;
import com.helger.io.resource.ClassPathResource;
import com.helger.io.resource.IReadableResource;
import com.helger.mime.IMimeType;
import com.helger.xml.microdom.IMicroDocument;
import com.helger.xml.microdom.IMicroElement;
import com.helger.xml.microdom.MicroDocument;
import com.helger.xml.microdom.convert.MicroTypeConverter;
import com.helger.xml.microdom.serialize.MicroReader;
import com.helger.xml.util.mime.MimeTypeInfo.ExtensionWithSource;
import com.helger.xml.util.mime.MimeTypeInfo.MimeTypeWithSource;

/**
 * This is the central manager for all {@link MimeTypeInfo} objects.
 *
 * @author Philip Helger
 */
@ThreadSafe
@Singleton
public class MimeTypeInfoManager
{
  @Immutable
  private static final class SingletonHolder
  {
    // Read default
    private static final MimeTypeInfoManager INSTANCE = new MimeTypeInfoManager ().readDefault ();
  }

  public static final String MIME_TYPE_INFO_XML = "codelists/mime-type-info.xml";

  private static volatile boolean s_bDefaultInstantiated = false;

  private final SimpleReadWriteLock m_aRWLock = new SimpleReadWriteLock ();
  @GuardedBy ("m_aRWLock")
  private final ICommonsList <MimeTypeInfo> m_aList = new CommonsArrayList <> ();
  @GuardedBy ("m_aRWLock")
  private final ICommonsMap <IMimeType, ICommonsList <MimeTypeInfo>> m_aMapMimeType = new CommonsTreeMap <> ();
  @GuardedBy ("m_aRWLock")
  private final ICommonsMap <String, ICommonsList <MimeTypeInfo>> m_aMapExt = new CommonsTreeMap <> ();

  /**
   * Create a new empty (!!) instance.
   */
  public MimeTypeInfoManager ()
  {}

  /**
   * @return <code>true</code> if the default instance has been instantiated.
   */
  public static boolean isDefaultInstantiated ()
  {
    return s_bDefaultInstantiated;
  }

  /**
   * @return The default instance that contains all predefined {@link MimeTypeInfo}s.
   */
  @NonNull
  public static MimeTypeInfoManager getDefaultInstance ()
  {
    final MimeTypeInfoManager ret = SingletonHolder.INSTANCE;
    s_bDefaultInstantiated = true;
    return ret;
  }

  /**
   * Read the default resource.
   *
   * @return this
   * @see #MIME_TYPE_INFO_XML
   */
  @NonNull
  public MimeTypeInfoManager readDefault ()
  {
    return read (new ClassPathResource (MIME_TYPE_INFO_XML));
  }

  /**
   * Read the information from the specified resource.
   *
   * @param aRes
   *        The resource to read. May not be <code>null</code>.
   * @return this
   */
  @NonNull
  public MimeTypeInfoManager read (@NonNull final IReadableResource aRes)
  {
    ValueEnforcer.notNull (aRes, "Resource");

    final IMicroDocument aDoc = MicroReader.readMicroXML (aRes);
    if (aDoc == null)
      throw new IllegalArgumentException ("Failed to read MimeTypeInfo resource " + aRes);

    aDoc.getDocumentElement ().forAllChildElements (eItem -> {
      final MimeTypeInfo aInfo = MicroTypeConverter.convertToNative (eItem, MimeTypeInfo.class);
      registerMimeType (aInfo);
    });
    return this;
  }

  /**
   * Remove all registered mime types
   *
   * @return {@link EChange}.
   */
  @NonNull
  public EChange clearCache ()
  {
    return m_aRWLock.writeLockedGet (() -> {
      EChange ret = m_aList.removeAll ();
      if (!m_aMapExt.isEmpty ())
      {
        m_aMapExt.clear ();
        ret = EChange.CHANGED;
      }
      if (!m_aMapMimeType.isEmpty ())
      {
        m_aMapMimeType.clear ();
        ret = EChange.CHANGED;
      }
      return ret;
    });
  }

  /**
   * Clear all registered MIME types and re-read the default resource.
   */
  public void reinitializeToDefault ()
  {
    clearCache ();
    readDefault ();
  }

  /**
   * @return All registered MIME type information as a micro XML document. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableCopy
  public IMicroDocument getAsDocument ()
  {
    final IMicroDocument aDoc = new MicroDocument ();
    final IMicroElement eRoot = aDoc.addElement ("mime-type-info");

    m_aRWLock.readLocked (() -> {
      for (final MimeTypeInfo aInfo : m_aList.getSorted (Comparator.comparing (MimeTypeInfo::getPrimaryMimeTypeString)))
        eRoot.addChild (MicroTypeConverter.convertToMicroElement (aInfo, "item"));
    });

    return aDoc;
  }

  /**
   * Register a new MIME type info. The MIME type must be unique - no duplicate MIME types are
   * allowed.
   *
   * @param aInfo
   *        The MIME type info to register. May not be <code>null</code>.
   * @throws IllegalArgumentException
   *         If a MIME type is already registered.
   */
  public void registerMimeType (@NonNull final MimeTypeInfo aInfo)
  {
    ValueEnforcer.notNull (aInfo, "Info");
    final ICommonsSet <MimeTypeWithSource> aMimeTypes = aInfo.getAllMimeTypesWithSource ();
    final ICommonsSet <ExtensionWithSource> aExtensions = aInfo.getAllExtensionsWithSource ();

    // Check if MimeType is unique
    // Note: Extension must not be unique
    m_aRWLock.readLocked (() -> {
      for (final MimeTypeWithSource aMimeType : aMimeTypes)
      {
        final ICommonsList <MimeTypeInfo> aExisting = m_aMapMimeType.get (aMimeType.getMimeType ());
        if (aExisting != null)
          throw new IllegalArgumentException ("Cannot register " +
                                              aInfo +
                                              ". A mapping for mime type '" +
                                              aMimeType +
                                              "' is already registered: " +
                                              aExisting);
      }
    });

    // Perform changes
    m_aRWLock.writeLocked (() -> {
      m_aList.add (aInfo);
      for (final MimeTypeWithSource aMimeType : aMimeTypes)
        m_aMapMimeType.computeIfAbsent (aMimeType.getMimeType (), k -> new CommonsArrayList <> ()).add (aInfo);
      for (final ExtensionWithSource aExt : aExtensions)
        m_aMapExt.computeIfAbsent (aExt.getExtension (), k -> new CommonsArrayList <> ()).add (aInfo);
    });
  }

  /**
   * Add an extension to an existing MIME type info.
   *
   * @param aInfo
   *        The MIME type info to add the extension to. May not be <code>null</code>.
   * @param aExt
   *        The extension to add. May not be <code>null</code>.
   */
  @VisibleForTesting
  public final void addExtension (@NonNull final MimeTypeInfo aInfo, @NonNull final ExtensionWithSource aExt)
  {
    ValueEnforcer.notNull (aInfo, "Info");
    ValueEnforcer.notNull (aExt, "Ext");

    m_aRWLock.writeLocked (() -> {
      m_aMapExt.computeIfAbsent (aExt.getExtension (), k -> new CommonsArrayList <> ()).add (aInfo);
      aInfo.addExtension (aExt);
    });
  }

  /**
   * Add an additional MIME type to an existing MIME type info.
   *
   * @param aInfo
   *        The MIME type info to add the MIME type to. May not be <code>null</code>.
   * @param aMimeType
   *        The MIME type to add. May not be <code>null</code>.
   */
  @VisibleForTesting
  public final void addMimeType (@NonNull final MimeTypeInfo aInfo, @NonNull final MimeTypeWithSource aMimeType)
  {
    ValueEnforcer.notNull (aInfo, "Info");
    ValueEnforcer.notNull (aMimeType, "MimeType");

    m_aRWLock.writeLocked (() -> {
      m_aMapMimeType.computeIfAbsent (aMimeType.getMimeType (), k -> new CommonsArrayList <> ()).add (aInfo);
      aInfo.addMimeType (aMimeType);
    });
  }

  /**
   * Get all MIME type infos associated with the extension of the specified file.
   *
   * @param aFile
   *        The file to get the infos for. May be <code>null</code>.
   * @return <code>null</code> if the passed file is <code>null</code> or if no matching extension
   *         is registered.
   */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsList <MimeTypeInfo> getAllInfosOfFilename (@Nullable final File aFile)
  {
    if (aFile == null)
      return null;

    final String sExtension = FilenameHelper.getExtension (aFile);
    return getAllInfosOfExtension (sExtension);
  }

  /**
   * Get all MIME type infos associated with the extension of the specified filename.
   *
   * @param sFilename
   *        The filename to get the infos for. May be <code>null</code> or empty.
   * @return <code>null</code> if the passed filename is <code>null</code> or empty, or if no
   *         matching extension is registered.
   */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsList <MimeTypeInfo> getAllInfosOfFilename (@Nullable final String sFilename)
  {
    if (StringHelper.isEmpty (sFilename))
      return null;

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return getAllInfosOfExtension (sExtension);
  }

  /**
   * Get all infos associated with the specified filename extension.
   *
   * @param sExtension
   *        The extension to search. May be <code>null</code> or empty.
   * @return <code>null</code> if the passed extension is <code>null</code> or if no such extension
   *         is registered.
   */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsList <MimeTypeInfo> getAllInfosOfExtension (@Nullable final String sExtension)
  {
    // Extension may be empty!
    if (sExtension == null)
      return null;

    return m_aRWLock.readLockedGet (() -> {
      ICommonsList <MimeTypeInfo> ret = m_aMapExt.get (sExtension);
      if (ret == null)
      {
        // Especially on Windows, sometimes file extensions like "JPG" can be
        // found. Therefore also test for the lowercase version of the
        // extension.
        ret = m_aMapExt.get (sExtension.toLowerCase (Locale.US));
      }
      // Create a copy if present
      return ret == null ? null : ret.getClone ();
    });
  }

  /**
   * Get all infos associated with the passed mime type.
   *
   * @param aMimeType
   *        The mime type to search. May be <code>null</code>.
   * @return <code>null</code> if a <code>null</code> mime type was passed or the passed mime type
   *         is unknown.
   */
  @Nullable
  @ReturnsMutableCopy
  public ICommonsList <MimeTypeInfo> getAllInfosOfMimeType (@Nullable final IMimeType aMimeType)
  {
    if (aMimeType == null)
      return null;

    final ICommonsList <MimeTypeInfo> ret = m_aRWLock.readLockedGet (() -> m_aMapMimeType.get (aMimeType));

    // Create a copy if present
    return ret == null ? null : ret.getClone ();
  }

  /**
   * @return A non-<code>null</code> set with all mime types infos known to this instance.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsList <MimeTypeInfo> getAllMimeTypeInfos ()
  {
    return m_aRWLock.readLockedGet (m_aList::getClone);
  }

  /**
   * @return A non-<code>null</code> set with all mime types known to this instance.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <IMimeType> getAllMimeTypes ()
  {
    final ICommonsOrderedSet <IMimeType> ret = new CommonsLinkedHashSet <> ();
    m_aRWLock.readLocked (() -> m_aList.forEach (i -> ret.addAll (i.getAllMimeTypes ())));
    return ret;
  }

  /**
   * @return A non-<code>null</code> set with all mime types known to this instance.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <String> getAllMimeTypeStrings ()
  {
    final ICommonsOrderedSet <String> ret = new CommonsLinkedHashSet <> ();
    m_aRWLock.readLocked (() -> m_aList.forEach (i -> ret.addAll (i.getAllMimeTypeStrings ())));
    return ret;
  }

  /**
   * Check if any mime type is registered for the extension of the specified filename.
   *
   * @param sFilename
   *        The filename to search. May neither be <code>null</code> nor empty.
   * @return <code>true</code> if at least one mime type is associated with the extension of the
   *         passed filename, <code>false</code> otherwise.
   */
  public boolean containsMimeTypeForFilename (@NonNull @Nonempty final String sFilename)
  {
    ValueEnforcer.notEmpty (sFilename, "Filename");

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return containsMimeTypeForExtension (sExtension);
  }

  /**
   * Get all mime types that are associated to the extension of the specified filename.
   *
   * @param sFilename
   *        The filename to search. May neither be <code>null</code> nor empty.
   * @return Never <code>null</code> but maybe empty set if no mime type is associated with the
   *         extension of the passed filename.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsSet <IMimeType> getAllMimeTypesForFilename (@NonNull @Nonempty final String sFilename)
  {
    ValueEnforcer.notEmpty (sFilename, "Filename");

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return getAllMimeTypesForExtension (sExtension);
  }

  /**
   * Get all mime types that are associated to the extension of the specified filename.
   *
   * @param sFilename
   *        The filename to search. May neither be <code>null</code> nor empty.
   * @return Never <code>null</code> but maybe empty set if no mime type is associated with the
   *         extension of the passed filename.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsSet <String> getAllMimeTypeStringsForFilename (@NonNull @Nonempty final String sFilename)
  {
    ValueEnforcer.notEmpty (sFilename, "Filename");

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return getAllMimeTypeStringsForExtension (sExtension);
  }

  /**
   * Get the primary (=first) mime type associated with the specified filename.
   *
   * @param sFilename
   *        The filename to retrieve the primary mime type from. May neither be <code>null</code>
   *        nor empty.
   * @return <code>null</code> if no mime type is associated with the extension of the passed
   *         filename
   */
  @Nullable
  public IMimeType getPrimaryMimeTypeForFilename (@NonNull @Nonempty final String sFilename)
  {
    ValueEnforcer.notEmpty (sFilename, "Filename");

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return getPrimaryMimeTypeForExtension (sExtension);
  }

  /**
   * Get the primary (=first) mime type associated with the specified filename.
   *
   * @param sFilename
   *        The filename to retrieve the primary mime type from. May neither be <code>null</code>
   *        nor empty.
   * @return <code>null</code> if no mime type is associated with the extension of the passed
   *         filename
   */
  @Nullable
  public String getPrimaryMimeTypeStringForFilename (@NonNull @Nonempty final String sFilename)
  {
    ValueEnforcer.notEmpty (sFilename, "Filename");

    final String sExtension = FilenameHelper.getExtension (sFilename);
    return getPrimaryMimeTypeStringForExtension (sExtension);
  }

  /**
   * Check if any mime type is associated with the passed extension
   *
   * @param sExtension
   *        The filename extension to search. May not be <code>null</code>.
   * @return <code>true</code> if at least one mime type is associated, <code>false</code> if no
   *         mime type is associated with the extension
   */
  public boolean containsMimeTypeForExtension (@NonNull final String sExtension)
  {
    ValueEnforcer.notNull (sExtension, "Extension");

    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfExtension (sExtension);
    return CollectionHelper.isNotEmpty (aInfos);
  }

  /**
   * Get all mime types that are associated to the specified filename extension.
   *
   * @param sExtension
   *        The filename extension to search. May not be <code>null</code>.
   * @return Never <code>null</code> but maybe empty set if no mime type is associated with the
   *         passed extension.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <IMimeType> getAllMimeTypesForExtension (@NonNull final String sExtension)
  {
    ValueEnforcer.notNull (sExtension, "Extension");

    final ICommonsOrderedSet <IMimeType> ret = new CommonsLinkedHashSet <> ();
    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfExtension (sExtension);
    if (aInfos != null)
      for (final MimeTypeInfo aInfo : aInfos)
        ret.addAll (aInfo.getAllMimeTypes ());
    return ret;
  }

  /**
   * Get all mime types that are associated to the specified filename extension.
   *
   * @param sExtension
   *        The filename extension to search. May not be <code>null</code>.
   * @return Never <code>null</code> but maybe empty set if no mime type is associated with the
   *         passed extension.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <String> getAllMimeTypeStringsForExtension (@NonNull final String sExtension)
  {
    ValueEnforcer.notNull (sExtension, "Extension");

    final ICommonsOrderedSet <String> ret = new CommonsLinkedHashSet <> ();
    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfExtension (sExtension);
    if (aInfos != null)
      for (final MimeTypeInfo aInfo : aInfos)
        ret.addAll (aInfo.getAllMimeTypeStrings ());
    return ret;
  }

  /**
   * Get the primary (=first) mime type that is associated to the specified filename extension.
   *
   * @param sExtension
   *        The filename extension to search. May not be <code>null</code>.
   * @return <code>null</code> if no mime type is associated with the passed extension.
   */
  @Nullable
  public IMimeType getPrimaryMimeTypeForExtension (@NonNull final String sExtension)
  {
    ValueEnforcer.notNull (sExtension, "Extension");

    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfExtension (sExtension);
    if (aInfos != null && aInfos.isNotEmpty ())
      return aInfos.getFirstOrNull ().getPrimaryMimeType ();
    return null;
  }

  /**
   * Get the primary (=first) mime type that is associated to the specified filename extension.
   *
   * @param sExtension
   *        The filename extension to search. May not be <code>null</code>.
   * @return <code>null</code> if no mime type is associated with the passed extension.
   */
  @Nullable
  public String getPrimaryMimeTypeStringForExtension (@NonNull final String sExtension)
  {
    ValueEnforcer.notNull (sExtension, "Extension");

    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfExtension (sExtension);
    if (aInfos != null && aInfos.isNotEmpty ())
      return aInfos.getFirstOrNull ().getPrimaryMimeTypeString ();
    return null;
  }

  /**
   * Get all extensions associated to the specified mime type
   *
   * @param aMimeType
   *        The mime type to search. May be <code>null</code>.
   * @return Never <code>null</code> but empty set if no extensions are present.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <String> getAllExtensionsOfMimeType (@Nullable final IMimeType aMimeType)
  {
    final ICommonsOrderedSet <String> ret = new CommonsLinkedHashSet <> ();
    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfMimeType (aMimeType);
    if (aInfos != null)
      for (final MimeTypeInfo aInfo : aInfos)
        ret.addAll (aInfo.getAllExtensions ());
    return ret;
  }

  /**
   * Get the primary (=first) extension for the specified mime type.
   *
   * @param aMimeType
   *        The mime type to be searched. May be <code>null</code>.
   * @return <code>null</code> if the mime type has no file extension assigned
   */
  @Nullable
  public String getPrimaryExtensionOfMimeType (@Nullable final IMimeType aMimeType)
  {
    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfMimeType (aMimeType);
    if (aInfos != null)
      for (final MimeTypeInfo aInfo : aInfos)
      {
        // Not every info has an extension!
        final String ret = aInfo.getPrimaryExtension ();
        if (ret != null)
          return ret;
      }
    return null;
  }

  /**
   * Get all globs (=filename patterns) associated to the specified mime type
   *
   * @param aMimeType
   *        The mime type to search. May be <code>null</code>.
   * @return Never <code>null</code> but empty set if no globs are present.
   */
  @NonNull
  @ReturnsMutableCopy
  public ICommonsOrderedSet <String> getAllGlobsOfMimeType (@Nullable final IMimeType aMimeType)
  {
    final ICommonsOrderedSet <String> ret = new CommonsLinkedHashSet <> ();
    final ICommonsList <MimeTypeInfo> aInfos = getAllInfosOfMimeType (aMimeType);
    if (aInfos != null)
      for (final MimeTypeInfo aInfo : aInfos)
        ret.addAll (aInfo.getAllGlobs ());
    return ret;
  }
}
