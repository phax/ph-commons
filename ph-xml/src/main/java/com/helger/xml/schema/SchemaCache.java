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
package com.helger.xml.schema;

import java.util.Collection;

import javax.xml.transform.Source;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.ls.LSResourceResolver;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;

import com.helger.annotation.Nonempty;
import com.helger.annotation.concurrent.ThreadSafe;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.state.EChange;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.cache.impl.ProviderCache;
import com.helger.cache.impl.ProviderCacheBuilder;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.ICommonsList;
import com.helger.io.resource.IReadableResource;
import com.helger.xml.transform.TransformSourceFactory;

/**
 * Base class for caching abstract {@link Schema} objects. A {@link Schema} is immutable and can
 * therefore safely be used in multi-threaded environments.
 *
 * @author Philip Helger
 */
@ThreadSafe
public class SchemaCache extends ProviderCache <ICommonsList <? extends IReadableResource>, Schema>
{
  private final String m_sSchemaTypeName;
  private final SchemaFactory m_aSchemaFactory;

  /**
   * Constructor.
   *
   * @param sSchemaTypeName
   *        The schema type name (e.g. "XSD"). May not be <code>null</code>.
   * @param aSchemaFactory
   *        The schema factory to use. May not be <code>null</code>.
   * @param aErrorHandler
   *        The error handler to use. May be <code>null</code>.
   * @param aResourceResolver
   *        The resource resolver to use. May be <code>null</code>.
   */
  public SchemaCache (@NonNull final String sSchemaTypeName,
                      @NonNull final SchemaFactory aSchemaFactory,
                      @Nullable final ErrorHandler aErrorHandler,
                      @Nullable final LSResourceResolver aResourceResolver)
  {
    super (new ProviderCacheBuilder <ICommonsList <? extends IReadableResource>, Schema> ().name (SchemaCache.class.getName () + "$" + sSchemaTypeName)
                                                                                           .maxSize (500)
                                                                                           .valueProvider (aKey -> createSchema (aSchemaFactory, sSchemaTypeName, aKey)));
    ValueEnforcer.notNull (sSchemaTypeName, "SchemaTypeName");
    ValueEnforcer.notNull (aSchemaFactory, "SchemaFactory");
    m_sSchemaTypeName = sSchemaTypeName;
    m_aSchemaFactory = aSchemaFactory;
    m_aSchemaFactory.setErrorHandler (aErrorHandler);
    m_aSchemaFactory.setResourceResolver (aResourceResolver);
  }

  /**
   * @return The schema type name as provided in the constructor. Never <code>null</code>.
   */
  @NonNull
  public final String getSchemaTypeName ()
  {
    return m_sSchemaTypeName;
  }

  /**
   * @return The schema factory as provided in the constructor. Never <code>null</code>.
   */
  @NonNull
  public final SchemaFactory getSchemaFactory ()
  {
    return m_aSchemaFactory;
  }

  /**
   * @return The error handler set on the schema factory. May be <code>null</code>.
   */
  @Nullable
  public ErrorHandler getErrorHandler ()
  {
    return m_aSchemaFactory.getErrorHandler ();
  }

  /**
   * @return The resource resolver set on the schema factory. May be <code>null</code>.
   */
  @Nullable
  public LSResourceResolver getResourceResolver ()
  {
    return m_aSchemaFactory.getResourceResolver ();
  }

  /**
   * Create a {@link Schema} from the provided resources using the given schema factory.
   *
   * @param aSchemaFactory
   *        The schema factory to use. May not be <code>null</code>.
   * @param sSchemaTypeName
   *        The schema type name for error messages. May not be <code>null</code>.
   * @param aResources
   *        The resources to compile. May neither be <code>null</code> nor empty.
   * @return The compiled {@link Schema}. Never <code>null</code>.
   */
  @NonNull
  public static Schema createSchema (@NonNull final SchemaFactory aSchemaFactory,
                                     @NonNull final String sSchemaTypeName,
                                     @NonNull @Nonempty final ICommonsList <? extends IReadableResource> aResources)
  {
    ValueEnforcer.notNull (aSchemaFactory, "SchemaFactory");
    ValueEnforcer.notNull (sSchemaTypeName, "SchemaTypeName");
    ValueEnforcer.notEmptyNoNullValue (aResources, "Resources");

    // Collect all sources
    final Source [] aSources = new Source [aResources.size ()];
    for (int i = 0; i < aResources.size (); ++i)
      aSources[i] = TransformSourceFactory.create (aResources.get (i));

    try
    {
      final Schema ret = aSchemaFactory.newSchema (aSources);
      if (ret == null)
        throw new IllegalStateException ("Failed to create " +
                                         sSchemaTypeName +
                                         " schema from " +
                                         aResources.toString ());
      return ret;
    }
    catch (final SAXException ex)
    {
      throw new IllegalArgumentException ("Failed to parse " + sSchemaTypeName + " from " + aResources.toString (), ex);
    }
  }

  /**
   * Get a cached {@link Schema} from a single resource.
   *
   * @param aResource
   *        The resource to parse into a {@link Schema}. May not be <code>null</code>.
   * @return Either the {@link Schema} from the cache or the newly compiled one.
   */
  @NonNull
  public final Schema getSchema (@NonNull final IReadableResource aResource)
  {
    ValueEnforcer.notNull (aResource, "Resource");

    return getFromCache (new CommonsArrayList <> (aResource));
  }

  /**
   * Get a cached {@link Schema} that consists of multiple resources.
   *
   * @param aResources
   *        The resources to parse into a single {@link Schema}. May neither <code>null</code> nor
   *        empty nor may it contain <code>null</code> elements.
   * @return Either the {@link Schema} from the cache or the newly compiled one.
   */
  @NonNull
  public final Schema getSchema (@NonNull @Nonempty final IReadableResource... aResources)
  {
    ValueEnforcer.notEmptyNoNullValue (aResources, "Resources");

    // Copy the values into a new list to avoid external modification
    return getFromCache (new CommonsArrayList <> (aResources));
  }

  /**
   * Get a cached {@link Schema} that consists of multiple resources.
   *
   * @param aResources
   *        The resources to parse into a single {@link Schema}. May neither <code>null</code> nor
   *        empty nor may it contain <code>null</code> elements.
   * @return Either the {@link Schema} from the cache or the newly compiled one.
   */
  @NonNull
  public final Schema getSchema (@NonNull @Nonempty final Collection <? extends IReadableResource> aResources)
  {
    ValueEnforcer.notEmptyNoNullValue (aResources, "Resources");

    // Copy the values into a new list to avoid external modification
    return getFromCache (new CommonsArrayList <> (aResources));
  }

  /**
   * Utility method to get the validator for a given schema using the error handler provided in the
   * constructor.
   *
   * @param aSchema
   *        The schema for which the validator is to be retrieved. May not be <code>null</code>.
   * @return The validator and never <code>null</code>.
   */
  @NonNull
  public final Validator getValidatorFromSchema (@NonNull final Schema aSchema)
  {
    ValueEnforcer.notNull (aSchema, "Schema");

    final Validator aValidator = aSchema.newValidator ();
    aValidator.setErrorHandler (m_aSchemaFactory.getErrorHandler ());
    /*
     * Neither the resource resolver nor the external access properties of the SchemaFactory are
     * inherited by the Validator - see XMLSchemaValidationHelper.makeValidatorSecure - so both need
     * to be applied explicitly here.
     */
    aValidator.setResourceResolver (m_aSchemaFactory.getResourceResolver ());
    XMLSchemaValidationHelper.makeValidatorSecure (aValidator);
    return aValidator;
  }

  /**
   * Get a new validator based on the {@link Schema} that consists of a single resource.
   *
   * @param aResource
   *        The resource to parse into a single {@link Schema}. May not be <code>null</code>.
   * @return A new {@link Validator} object. Never <code>null</code>.
   * @see #getSchema(IReadableResource)
   */
  @NonNull
  public final Validator getValidator (@NonNull final IReadableResource aResource)
  {
    return getValidatorFromSchema (getSchema (aResource));
  }

  /**
   * Get a new validator based on the {@link Schema} that consists of multiple resources.
   *
   * @param aResources
   *        The resources to parse into a single {@link Schema}. May neither <code>null</code> nor
   *        empty nor may it contain <code>null</code> elements.
   * @return A new {@link Validator} object. Never <code>null</code>.
   * @see #getSchema(IReadableResource...)
   */
  @NonNull
  public final Validator getValidator (@NonNull @Nonempty final IReadableResource... aResources)
  {
    return getValidatorFromSchema (getSchema (aResources));
  }

  /**
   * Get a new validator based on the {@link Schema} that consists of multiple resources.
   *
   * @param aResources
   *        The resources to parse into a single {@link Schema}. May neither <code>null</code> nor
   *        empty nor may it contain <code>null</code> elements.
   * @return A new {@link Validator} object. Never <code>null</code>.
   * @see #getSchema(Collection)
   */
  @NonNull
  public final Validator getValidator (@NonNull @Nonempty final Collection <? extends IReadableResource> aResources)
  {
    return getValidatorFromSchema (getSchema (aResources));
  }

  /**
   * Utility method to remove a single resource from the schema cache.
   *
   * @param aKey
   *        The resource to remove. May not be <code>null</code>.
   * @return {@link EChange}.
   */
  @NonNull
  public EChange removeFromCache (@NonNull final IReadableResource aKey)
  {
    ValueEnforcer.notNull (aKey, "Key");
    return removeFromCache (new CommonsArrayList <> (aKey));
  }

  @Override
  public String toString ()
  {
    return ToStringGenerator.getDerived (super.toString ()).append ("SchemaTypeName", m_sSchemaTypeName).getToString ();
  }
}
