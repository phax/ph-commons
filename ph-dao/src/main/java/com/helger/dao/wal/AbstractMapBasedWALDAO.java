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
package com.helger.dao.wal;

import java.util.Collection;
import java.util.Comparator;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.ELockType;
import com.helger.annotation.concurrent.GuardedBy;
import com.helger.annotation.concurrent.IsLocked;
import com.helger.annotation.concurrent.MustBeLocked;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.annotation.misc.DevelopersNote;
import com.helger.annotation.style.CodingStyleguideUnaware;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.annotation.style.ReturnsMutableObject;
import com.helger.base.callback.CallbackList;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.functional.Predicates;
import com.helger.base.id.IHasID;
import com.helger.base.lang.clazz.ClassHelper;
import com.helger.base.state.EChange;
import com.helger.base.string.StringHelper;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.base.wrapper.Wrapper;
import com.helger.collection.CollectionFind;
import com.helger.collection.CollectionHelper;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsHashMap;
import com.helger.collection.commons.CommonsLinkedHashMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsSet;
import com.helger.collection.paging.IPagingSpec;
import com.helger.collection.paging.PagingHelper;
import com.helger.dao.DAOException;
import com.helger.dao.EDAOActionType;
import com.helger.io.relative.IFileRelativeIO;
import com.helger.xml.microdom.IMicroDocument;
import com.helger.xml.microdom.IMicroElement;
import com.helger.xml.microdom.MicroDocument;
import com.helger.xml.microdom.convert.MicroTypeConverter;

/**
 * Base class for WAL based DAO that uses a simple {@link ICommonsMap} for data storage.
 *
 * @author Philip Helger
 * @param <INTERFACETYPE>
 *        Interface type to be handled
 * @param <IMPLTYPE>
 *        Implementation type to be handled
 */
@ThreadSafe
public abstract class AbstractMapBasedWALDAO <INTERFACETYPE extends IHasID <String>, IMPLTYPE extends INTERFACETYPE>
                                             extends
                                             AbstractWALDAO <IMPLTYPE> implements
                                             IMapBasedDAO <INTERFACETYPE>
{
  /**
   * Extensible constructor parameter builder. Must be static because it is used in the constructor
   * and no <code>this</code> is present.
   *
   * @author Philip Helger
   * @param <IMPLTYPE>
   *        Implementation type to use.
   */
  @NotThreadSafe
  public static final class InitSettings <IMPLTYPE>
  {
    private boolean m_bDoInitialRead = true;
    private Supplier <ICommonsMap <String, IMPLTYPE>> m_aMapSupplier = CommonsHashMap::new;
    private Predicate <IMicroElement> m_aReadElementFilter = Predicates.all ();

    /**
     * Set whether the initial read should happen in the constructor.
     *
     * @param bDoInitialRead
     *        <code>true</code> to perform initial read, <code>false</code> to skip it.
     * @return this for chaining
     */
    @NonNull
    public InitSettings <IMPLTYPE> setDoInitialRead (final boolean bDoInitialRead)
    {
      m_bDoInitialRead = bDoInitialRead;
      return this;
    }

    /**
     * Set the supplier for the internal map. By default a {@link CommonsHashMap} is used.
     *
     * @param aMapSupplier
     *        The map supplier to use. May not be <code>null</code>.
     * @return this for chaining
     */
    @NonNull
    public InitSettings <IMPLTYPE> setMapSupplier (@NonNull final Supplier <ICommonsMap <String, IMPLTYPE>> aMapSupplier)
    {
      m_aMapSupplier = ValueEnforcer.notNull (aMapSupplier, "MapSupplier");
      return this;
    }

    /**
     * Use an ordered (linked hash) map supplier for the internal map.
     *
     * @return this for chaining
     */
    @NonNull
    public InitSettings <IMPLTYPE> setOrderedMapSupplier ()
    {
      return setMapSupplier (CommonsLinkedHashMap::new);
    }

    /**
     * Set a filter that is applied when reading elements from the XML document.
     *
     * @param aReadElementFilter
     *        The filter to apply. May not be <code>null</code>.
     * @return this for chaining
     */
    @NonNull
    public InitSettings <IMPLTYPE> setReadElementFilter (@NonNull final Predicate <IMicroElement> aReadElementFilter)
    {
      m_aReadElementFilter = ValueEnforcer.notNull (aReadElementFilter, "ReadElementFilter");
      return this;
    }
  }

  protected static final String ELEMENT_ROOT = "root";
  protected static final String ELEMENT_ITEM = "item";

  @GuardedBy ("m_aRWLock")
  private final ICommonsMap <String, IMPLTYPE> m_aMap;
  private final CallbackList <IDAOChangeCallback <INTERFACETYPE>> m_aCallbacks = new CallbackList <> ();
  private final Predicate <IMicroElement> m_aReadElementFilter;

  /**
   * Default constructor. Automatically tries to read the file in the constructor (except this is
   * changed in the init settings). WAL based classes must have a fixed filename!
   *
   * @param aImplClass
   *        Implementation class. May not be <code>null</code>.
   * @param aIO
   *        IO abstraction to be used. May not be <code>null</code>.
   * @param sFilename
   *        The filename to read and write.
   * @param aInitSettings
   *        Optional initialisation settings to be used. May not be <code>null</code>.
   * @throws DAOException
   *         If reading and reading fails
   */
  protected AbstractMapBasedWALDAO (@NonNull final Class <IMPLTYPE> aImplClass,
                                    @NonNull final IFileRelativeIO aIO,
                                    @Nullable final String sFilename,
                                    @NonNull final InitSettings <IMPLTYPE> aInitSettings) throws DAOException
  {
    super (aImplClass, aIO, () -> sFilename);
    m_aMap = aInitSettings.m_aMapSupplier.get ();
    m_aReadElementFilter = aInitSettings.m_aReadElementFilter;
    if (aInitSettings.m_bDoInitialRead)
      initialRead ();
  }

  @Override
  @MustBeLocked (ELockType.WRITE)
  protected void onRecoveryCreate (@NonNull final IMPLTYPE aItem)
  {
    _addItem (aItem, EDAOActionType.CREATE);
  }

  @Override
  @MustBeLocked (ELockType.WRITE)
  protected void onRecoveryUpdate (@NonNull final IMPLTYPE aItem)
  {
    _addItem (aItem, EDAOActionType.UPDATE);
  }

  @Override
  @MustBeLocked (ELockType.WRITE)
  protected void onRecoveryDelete (@NonNull final IMPLTYPE aItem)
  {
    m_aMap.remove (aItem.getID (), aItem);
  }

  @Override
  @NonNull
  protected EChange onRead (@NonNull final IMicroDocument aDoc)
  {
    // Read all child elements independent of the name - soft migration
    final Class <IMPLTYPE> aDataTypeClass = getDataTypeClass ();
    final Wrapper <EChange> aChange = Wrapper.of (EChange.UNCHANGED);

    aDoc.getDocumentElement ().forAllChildElements (m_aReadElementFilter, eItem -> {
      final IMPLTYPE aItem = MicroTypeConverter.convertToNative (eItem, aDataTypeClass);
      _addItem (aItem, EDAOActionType.CREATE);
      if (aItem instanceof final IDAOReadChangeAware aChangeAware)
        if (aChangeAware.isReadChanged ())
        {
          // Remember that something was changed while reading
          aChange.set (EChange.CHANGED);
        }
    });
    return aChange.get ();
  }

  @MustBeLocked (ELockType.READ)
  @CodingStyleguideUnaware
  protected final Collection <IMPLTYPE> internalGetAllSortedByKey ()
  {
    return m_aMap.getSortedByKey (Comparator.naturalOrder ()).values ();
  }

  @Override
  @NonNull
  @MustBeLocked (ELockType.READ)
  protected IMicroDocument createWriteData ()
  {
    final IMicroDocument aDoc = new MicroDocument ();
    final IMicroElement eRoot = aDoc.addElement (ELEMENT_ROOT);
    for (final IMPLTYPE aItem : internalGetAllSortedByKey ())
      eRoot.addChild (MicroTypeConverter.convertToMicroElement (aItem, ELEMENT_ITEM));
    return aDoc;
  }

  /**
   * @return The mutable callback list for DAO change events. Never <code>null</code>.
   */
  @NonNull
  @ReturnsMutableObject
  public final CallbackList <IDAOChangeCallback <INTERFACETYPE>> callbacks ()
  {
    return m_aCallbacks;
  }

  /**
   * Add or update an item. Must only be invoked inside a write-lock.
   *
   * @param aItem
   *        The item to be added or updated
   * @param eActionType
   *        The action type. Must be CREATE or UPDATE!
   * @throws IllegalArgumentException
   *         If on CREATE an item with the same ID is already contained. If on UPDATE an item with
   *         the provided ID does NOT exist.
   */
  @MustBeLocked (ELockType.WRITE)
  private void _addItem (@NonNull final IMPLTYPE aItem, @NonNull final EDAOActionType eActionType)
  {
    ValueEnforcer.notNull (aItem, "Item");
    ValueEnforcer.isTrue (eActionType == EDAOActionType.CREATE || eActionType == EDAOActionType.UPDATE,
                          "Invalid action type provided!");

    final String sID = aItem.getID ();
    final IMPLTYPE aOldItem = m_aMap.get (sID);
    if (eActionType == EDAOActionType.CREATE)
    {
      if (aOldItem != null)
        throw new IllegalArgumentException (ClassHelper.getClassLocalName (getDataTypeClass ()) +
                                            " with ID '" +
                                            sID +
                                            "' is already in use and can therefore not be created again. Old item = " +
                                            aOldItem +
                                            "; New item = " +
                                            aItem);
    }
    else
    {
      // Update
      if (aOldItem == null)
        throw new IllegalArgumentException (ClassHelper.getClassLocalName (getDataTypeClass ()) +
                                            " with ID '" +
                                            sID +
                                            "' is not yet in use and can therefore not be updated! Updated item = " +
                                            aItem);
    }

    m_aMap.put (sID, aItem);
  }

  /**
   * The super method must be called every time something changed in the DAO. It triggers the
   * writing to a file if auto-save is active. This method must be called within a write-lock as it
   * is not locked!
   *
   * @param aModifiedElement
   *        The modified data element. May not be <code>null</code>.
   * @param eActionType
   *        The action that was performed. May not be <code>null</code>.
   * @deprecated Avoid that this method is overridden
   */
  @Override
  @MustBeLocked (ELockType.WRITE)
  @Deprecated (forRemoval = false)
  @DevelopersNote ("Avoid that this method is overridden")
  protected final void markAsChanged (@NonNull final IMPLTYPE aModifiedElement,
                                      @NonNull final EDAOActionType eActionType)
  {
    super.markAsChanged (aModifiedElement, eActionType);
  }

  /**
   * Add an item including invoking the callback. Must only be invoked inside a write-lock.
   *
   * @param aNewItem
   *        The item to be added. May not be <code>null</code>.
   * @return The passed parameter as-is. Never <code>null</code>.
   * @throws IllegalArgumentException
   *         If an item with the same ID is already contained
   */
  @MustBeLocked (ELockType.WRITE)
  @NonNull
  protected final IMPLTYPE internalCreateItem (@NonNull final IMPLTYPE aNewItem)
  {
    return internalCreateItem (aNewItem, true);
  }

  /**
   * Add an item including invoking the callback. Must only be invoked inside a write-lock.
   *
   * @param aNewItem
   *        The item to be added. May not be <code>null</code>.
   * @param bInvokeCallbacks
   *        <code>true</code> to invoke callbacks, <code>false</code> to not do so.
   * @return The passed parameter as-is. Never <code>null</code>.
   * @throws IllegalArgumentException
   *         If an item with the same ID is already contained
   * @since 9.2.1
   */
  @MustBeLocked (ELockType.WRITE)
  @NonNull
  protected final IMPLTYPE internalCreateItem (@NonNull final IMPLTYPE aNewItem, final boolean bInvokeCallbacks)
  {
    // Add to map
    _addItem (aNewItem, EDAOActionType.CREATE);

    // Trigger save changes
    super.markAsChanged (aNewItem, EDAOActionType.CREATE);

    if (bInvokeCallbacks)
    {
      // Invoke callbacks
      m_aCallbacks.forEach (aCB -> aCB.onCreateItem (aNewItem));
    }
    return aNewItem;
  }

  /**
   * Update an existing item including invoking the callback. Must only be invoked inside a
   * write-lock.
   *
   * @param aItem
   *        The item to be updated. May not be <code>null</code>.
   * @throws IllegalArgumentException
   *         If no item with the same ID is already contained
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalUpdateItem (@NonNull final IMPLTYPE aItem)
  {
    internalUpdateItem (aItem, true);
  }

  /**
   * Update an existing item including invoking the callback. Must only be invoked inside a
   * write-lock.
   *
   * @param aItem
   *        The item to be updated. May not be <code>null</code>.
   * @param bInvokeCallbacks
   *        <code>true</code> to invoke callbacks, <code>false</code> to not do so.
   * @throws IllegalArgumentException
   *         If no item with the same ID is already contained
   * @since 9.2.1
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalUpdateItem (@NonNull final IMPLTYPE aItem, final boolean bInvokeCallbacks)
  {
    // Add to map - ensure to overwrite any existing
    _addItem (aItem, EDAOActionType.UPDATE);

    // Trigger save changes
    super.markAsChanged (aItem, EDAOActionType.UPDATE);

    if (bInvokeCallbacks)
    {
      // Invoke callbacks
      m_aCallbacks.forEach (aCB -> aCB.onUpdateItem (aItem));
    }
  }

  /**
   * Delete the item by removing it from the map. If something was remove the onDeleteItem callback
   * is invoked. Must only be invoked inside a write-lock.
   *
   * @param sID
   *        The ID to be removed. May be <code>null</code>.
   * @return The deleted item. If <code>null</code> no such item was found and therefore nothing was
   *         removed.
   */
  @MustBeLocked (ELockType.WRITE)
  @Nullable
  protected final IMPLTYPE internalDeleteItem (@Nullable final String sID)
  {
    return internalDeleteItem (sID, true);
  }

  /**
   * Delete the item by removing it from the map. If something was remove the onDeleteItem callback
   * is invoked. Must only be invoked inside a write-lock.
   *
   * @param sID
   *        The ID to be removed. May be <code>null</code>.
   * @param bInvokeCallbacks
   *        <code>true</code> to invoke callbacks, <code>false</code> to not do so.
   * @return The deleted item. If <code>null</code> no such item was found and therefore nothing was
   *         removed.
   * @since 9.2.1
   */
  @MustBeLocked (ELockType.WRITE)
  @Nullable
  protected final IMPLTYPE internalDeleteItem (@Nullable final String sID, final boolean bInvokeCallbacks)
  {
    if (StringHelper.isEmpty (sID))
      return null;

    final IMPLTYPE aDeletedItem = m_aMap.remove (sID);
    if (aDeletedItem == null)
      return null;

    // Trigger save changes
    super.markAsChanged (aDeletedItem, EDAOActionType.DELETE);

    if (bInvokeCallbacks)
    {
      // Invoke callbacks
      m_aCallbacks.forEach (aCB -> aCB.onDeleteItem (aDeletedItem));
    }
    return aDeletedItem;
  }

  /**
   * Mark an item as "deleted" without actually deleting it from the map. This method only triggers
   * the update action but does not alter the item. Must only be invoked inside a write-lock.
   *
   * @param aItem
   *        The item that was marked as "deleted"
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalMarkItemDeleted (@NonNull final IMPLTYPE aItem)
  {
    internalMarkItemDeleted (aItem, true);
  }

  /**
   * Mark an item as "deleted" without actually deleting it from the map. This method only triggers
   * the update action but does not alter the item. Must only be invoked inside a write-lock.
   *
   * @param aItem
   *        The item that was marked as "deleted"
   * @param bInvokeCallbacks
   *        <code>true</code> to invoke callbacks, <code>false</code> to not do so.
   * @since 9.2.1
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalMarkItemDeleted (@NonNull final IMPLTYPE aItem, final boolean bInvokeCallbacks)
  {
    // Trigger save changes
    super.markAsChanged (aItem, EDAOActionType.UPDATE);

    if (bInvokeCallbacks)
    {
      // Invoke callbacks
      m_aCallbacks.forEach (aCB -> aCB.onMarkItemDeleted (aItem));
    }
  }

  /**
   * Mark an item as "no longer deleted" without actually adding it to the map. This method only
   * triggers the update action but does not alter the item. Must only be invoked inside a
   * write-lock.
   *
   * @param aItem
   *        The item that was marked as "no longer deleted"
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalMarkItemUndeleted (@NonNull final IMPLTYPE aItem)
  {
    internalMarkItemUndeleted (aItem, true);
  }

  /**
   * Mark an item as "no longer deleted" without actually adding it to the map. This method only
   * triggers the update action but does not alter the item. Must only be invoked inside a
   * write-lock.
   *
   * @param aItem
   *        The item that was marked as "no longer deleted"
   * @param bInvokeCallbacks
   *        <code>true</code> to invoke callbacks, <code>false</code> to not do so.
   * @since 9.2.1
   */
  @MustBeLocked (ELockType.WRITE)
  protected final void internalMarkItemUndeleted (@NonNull final IMPLTYPE aItem, final boolean bInvokeCallbacks)
  {
    // Trigger save changes
    super.markAsChanged (aItem, EDAOActionType.UPDATE);

    if (bInvokeCallbacks)
    {
      // Invoke callbacks
      m_aCallbacks.forEach (aCB -> aCB.onMarkItemUndeleted (aItem));
    }
  }

  /**
   * Remove all items without triggering any callback. Must only be invoked inside a write-lock.
   *
   * @return {@link EChange#CHANGED} if something was contained, {@link EChange#UNCHANGED}
   *         otherwise.
   */
  @MustBeLocked (ELockType.WRITE)
  @NonNull
  protected final EChange internalRemoveAllItemsNoCallback ()
  {
    return m_aMap.removeAll ();
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  public final <T> ICommonsList <T> getNone ()
  {
    return new CommonsArrayList <> ();
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  @IsLocked (ELockType.READ)
  public final ICommonsList <INTERFACETYPE> getAll ()
  {
    // Use new CommonsArrayList to get the return type to NOT use "? extends
    // INTERFACETYPE"
    return m_aRWLock.readLockedGet (() -> new CommonsArrayList <> (m_aMap.values ()));
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  @IsLocked (ELockType.READ)
  public final ICommonsList <INTERFACETYPE> getAll (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    if (aFilter == null)
      return getAll ();

    // Use new CommonsArrayList to get the return type to NOT use "? extends
    // INTERFACETYPE"
    final ICommonsList <INTERFACETYPE> ret = new CommonsArrayList <> ();
    // (Runnable) cast for Java 9
    m_aRWLock.readLocked ((Runnable) () -> CollectionFind.findAll (m_aMap.values (), aFilter, ret::add));
    return ret;
  }

  /**
   * Get a single "page" of all contained items, optionally filtered and sorted. This is the
   * in-memory implementation of a paged query - the whole content is held in memory anyway.
   *
   * @param aFilter
   *        The filter to be applied. May be <code>null</code> in which case all items are
   *        considered.
   * @param aPagingSpec
   *        The paging specification to be applied. May not be <code>null</code>.
   * @param aComparator
   *        The comparator matching the sort fields of the paging specification. May be
   *        <code>null</code> in which case the order is undefined. It is up to the caller to
   *        resolve the sort fields onto a comparator, because only the caller knows the data model.
   * @return A non-<code>null</code> but maybe empty list.
   * @since 12.4.0
   */
  @NonNull
  @ReturnsMutableCopy
  public final ICommonsList <INTERFACETYPE> getAllPaged (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                                                         @NonNull final IPagingSpec aPagingSpec,
                                                         @Nullable final Comparator <? super INTERFACETYPE> aComparator)
  {
    ValueEnforcer.notNull (aPagingSpec, "PagingSpec");

    if (aPagingSpec.isEmptyPage ())
      return new CommonsArrayList <> ();

    // getAll is already a copy
    return PagingHelper.getPage (getAll (aFilter), aPagingSpec, aComparator);
  }

  @NonNull
  @ReturnsMutableCopy
  @IsLocked (ELockType.READ)
  protected final Iterable <IMPLTYPE> internalDirectGetAll ()
  {
    return m_aRWLock.readLockedGet (m_aMap::values);
  }

  @NonNull
  @ReturnsMutableCopy
  @IsLocked (ELockType.READ)
  protected final ICommonsList <IMPLTYPE> internalGetAll (@Nullable final Predicate <? super IMPLTYPE> aFilter)
  {
    return m_aRWLock.readLockedGet (() -> m_aMap.copyOfValues (aFilter));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void findAll (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                             @NonNull final Consumer <? super INTERFACETYPE> aConsumer)
  {
    // (Runnable) cast for Java 9
    m_aRWLock.readLocked ((Runnable) () -> CollectionFind.findAll (m_aMap.values (), aFilter, aConsumer));
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  @IsLocked (ELockType.READ)
  public final <RETTYPE> ICommonsList <RETTYPE> getAllMapped (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                                                              @NonNull final Function <? super INTERFACETYPE, ? extends RETTYPE> aMapper)
  {
    return m_aRWLock.readLockedGet (() -> m_aMap.copyOfValuesMapped (aFilter, aMapper));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final <RETTYPE> void findAllMapped (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                                             @NonNull final Function <? super INTERFACETYPE, ? extends RETTYPE> aMapper,
                                             @NonNull final Consumer <? super RETTYPE> aConsumer)
  {
    // (Runnable) cast for Java 9
    m_aRWLock.readLocked ((Runnable) () -> CollectionFind.findAllMapped (m_aMap.values (),
                                                                         aFilter,
                                                                         aMapper,
                                                                         aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  @Nullable
  public final INTERFACETYPE findFirst (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    return m_aRWLock.readLockedGet (() -> CollectionFind.findFirst (m_aMap.values (), aFilter));
  }

  /** {@inheritDoc} */
  @Nullable
  @IsLocked (ELockType.READ)
  public final <RETTYPE> RETTYPE findFirstMapped (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                                                  @NonNull final Function <? super INTERFACETYPE, ? extends RETTYPE> aMapper)
  {
    return m_aRWLock.readLockedGet (() -> CollectionFind.findFirstMapped (m_aMap.values (), aFilter, aMapper));
  }

  /** {@inheritDoc} */
  @Override
  @IsLocked (ELockType.READ)
  public final boolean isNotEmpty ()
  {
    return m_aRWLock.readLockedBoolean (m_aMap::isNotEmpty);
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean containsAny (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    return m_aRWLock.readLockedBoolean (() -> CollectionFind.containsAny (m_aMap.values (), aFilter));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean isEmpty ()
  {
    return m_aRWLock.readLockedBoolean (m_aMap::isEmpty);
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean containsNone (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    return m_aRWLock.readLockedBoolean (() -> CollectionFind.containsNone (m_aMap.values (), aFilter));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean containsOnly (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    return m_aRWLock.readLockedBoolean (() -> CollectionFind.containsOnly (m_aMap.values (), aFilter));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEach (@Nullable final BiConsumer <? super String, ? super INTERFACETYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEach (aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEach (@Nullable final BiPredicate <? super String, ? super INTERFACETYPE> aFilter,
                             @Nullable final BiConsumer <? super String, ? super INTERFACETYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEach (aFilter, aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEachKey (@Nullable final Consumer <? super String> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachKey (aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEachKey (@Nullable final Predicate <? super String> aFilter,
                                @Nullable final Consumer <? super String> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachKey (aFilter, aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEachValue (@Nullable final Consumer <? super INTERFACETYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachValue (aConsumer));
  }

  @IsLocked (ELockType.READ)
  protected final void internalForEachValue (@Nullable final Consumer <? super IMPLTYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachValue (aConsumer));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final void forEachValue (@Nullable final Predicate <? super INTERFACETYPE> aFilter,
                                  @Nullable final Consumer <? super INTERFACETYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachValue (aFilter, aConsumer));
  }

  @IsLocked (ELockType.READ)
  protected final void internalForEachValue (@Nullable final Predicate <? super IMPLTYPE> aFilter,
                                             @Nullable final Consumer <? super IMPLTYPE> aConsumer)
  {
    m_aRWLock.readLocked (() -> m_aMap.forEachValue (aFilter, aConsumer));
  }

  /**
   * Same as {@link #getOfID(String)} but the locking must happen on the called side.
   *
   * @param sID
   *        The ID to search. May be <code>null</code>.
   * @return <code>null</code> if no such item exists
   * @since 9.1.5
   */
  @Nullable
  @MustBeLocked (ELockType.READ)
  protected final IMPLTYPE internalGetOfID (@Nullable final String sID)
  {
    if (StringHelper.isEmpty (sID))
      return null;

    return m_aMap.get (sID);
  }

  /**
   * Find the element with the provided ID. Locking is done internally.
   *
   * @param sID
   *        The ID to search. May be <code>null</code>.
   * @return <code>null</code> if no such item exists
   */
  @Nullable
  @IsLocked (ELockType.READ)
  protected final IMPLTYPE getOfID (@Nullable final String sID)
  {
    if (StringHelper.isEmpty (sID))
      return null;

    return m_aRWLock.readLockedGet (() -> m_aMap.get (sID));
  }

  /**
   * Get the item at the specified index. This method only returns defined results if an ordered map
   * is used for data storage.
   *
   * @param nIndex
   *        The index to retrieve. Should be &ge; 0.
   * @return <code>null</code> if an invalid index was provided.
   */
  @Nullable
  @IsLocked (ELockType.READ)
  protected final INTERFACETYPE getAtIndex (@Nonnegative final int nIndex)
  {
    return m_aRWLock.readLockedGet (() -> CollectionHelper.getAtIndex (m_aMap.values (), nIndex));
  }

  @MustBeLocked (ELockType.READ)
  protected final boolean internalContainsWithID (@Nullable final String sID)
  {
    if (StringHelper.isEmpty (sID))
      return false;

    return m_aMap.containsKey (sID);
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean containsWithID (@Nullable final String sID)
  {
    if (StringHelper.isEmpty (sID))
      return false;

    return m_aRWLock.readLockedBoolean (() -> m_aMap.containsKey (sID));
  }

  /** {@inheritDoc} */
  @IsLocked (ELockType.READ)
  public final boolean containsAllIDs (@Nullable final Iterable <String> aIDs)
  {
    if (aIDs != null)
    {
      m_aRWLock.readLock ().lock ();
      try
      {
        for (final String sID : aIDs)
          if (!m_aMap.containsKey (sID))
            return false;
      }
      finally
      {
        m_aRWLock.readLock ().unlock ();
      }
    }
    return true;
  }

  /** {@inheritDoc} */
  @NonNull
  @ReturnsMutableCopy
  public final ICommonsSet <String> getAllIDs ()
  {
    return m_aRWLock.readLockedGet (m_aMap::copyOfKeySet);
  }

  /** {@inheritDoc} */
  @Nonnegative
  public final int size ()
  {
    return m_aRWLock.readLockedInt (m_aMap::size);
  }

  /** {@inheritDoc} */
  @Nonnegative
  public final int getCount (@Nullable final Predicate <? super INTERFACETYPE> aFilter)
  {
    return m_aRWLock.readLockedInt (() -> CollectionHelper.getCount (m_aMap.values (), aFilter));
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ())
                            .append ("Map", m_aMap)
                            .append ("Callbacks", m_aCallbacks)
                            .appendIfNotNull ("ReadElementFilter", m_aReadElementFilter)
                            .getToString ();
  }
}
