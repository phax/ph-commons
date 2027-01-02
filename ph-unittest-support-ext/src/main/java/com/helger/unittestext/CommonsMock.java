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
package com.helger.unittestext;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.Nonempty;
import com.helger.annotation.Nonnegative;
import com.helger.annotation.concurrent.Immutable;
import com.helger.annotation.concurrent.NotThreadSafe;
import com.helger.annotation.style.ReturnsMutableCopy;
import com.helger.base.CGlobal;
import com.helger.base.array.ArrayHelper;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.equals.EqualsHelper;
import com.helger.base.reflection.GenericReflection;
import com.helger.base.tostring.ToStringGenerator;
import com.helger.collection.commons.CommonsArrayList;
import com.helger.collection.commons.CommonsHashSet;
import com.helger.collection.commons.CommonsWeakHashMap;
import com.helger.collection.commons.ICommonsList;
import com.helger.collection.commons.ICommonsMap;
import com.helger.collection.commons.ICommonsSet;
import com.helger.datetime.helper.PDTFactory;
import com.helger.datetime.rt.OffsetDate;
import com.helger.datetime.xml.XMLOffsetDate;
import com.helger.datetime.xml.XMLOffsetDateTime;
import com.helger.datetime.xml.XMLOffsetTime;
import com.helger.typeconvert.trait.IGetterDirectTrait;
import com.helger.typeconvert.util.ClassHierarchyCache;

/**
 * Mock objects by invoking their constructors with arbitrary objects. It separates into static
 * mocking rules and "per instance" mocking rules. Static mocking rules apply to all instances of
 * this class whereas "per instance" mocking rules apply only to this instance.
 *
 * @author Philip Helger
 */
@NotThreadSafe
public final class CommonsMock
{
  /**
   * This class represents a parameter description for a single mockable type. It consists of a
   * parameter name (purely informational), parameter class (required) and a generic supplier.
   *
   * @author Philip Helger
   */
  @Immutable
  public static final class Param
  {
    private final String m_sParamName;
    private final Class <?> m_aParamClass;
    private final Supplier <?> m_aDefaultValueSupplier;

    /**
     * Constructor for a mock parameter
     *
     * @param sParamName
     *        Name of the parameter - informational only. May neither be <code>null</code> nor
     *        empty.
     * @param aParamClass
     *        The class of the parameter. May neither be <code>null</code> nor empty.
     * @param aDefaultValueSupplier
     *        The default value supplier in case the caller did not provide an argument. May not be
     *        <code>null</code>.
     * @param <T>
     *        data type of the parameter
     */
    public <T> Param (@NonNull @Nonempty final String sParamName,
                      @NonNull final Class <T> aParamClass,
                      @NonNull final Supplier <T> aDefaultValueSupplier)
    {
      m_sParamName = ValueEnforcer.notEmpty (sParamName, "ParamName");
      m_aParamClass = ValueEnforcer.notNull (aParamClass, "ParamClass");
      m_aDefaultValueSupplier = ValueEnforcer.notNull (aDefaultValueSupplier, "DefaultValueSupplier");
    }

    /**
     * @return The parameter name. Neither <code>null</code> nor empty.
     */
    @NonNull
    @Nonempty
    public String getParamName ()
    {
      return m_sParamName;
    }

    /**
     * @return The parameter class. Never <code>null</code>.
     */
    @NonNull
    public Class <?> getParamClass ()
    {
      return m_aParamClass;
    }

    /**
     * @return The default value wrapped in an {@link IGetterDirectTrait}. Never <code>null</code>.
     */
    @NonNull
    public IGetterDirectTrait getDefaultValue ()
    {
      final Object aDefaultValue = m_aDefaultValueSupplier.get ();
      return () -> aDefaultValue;
    }

    @Override
    public String toString ()
    {
      return new ToStringGenerator (this).append ("ParamName", m_sParamName)
                                       .append ("ParamClass", m_aParamClass)
                                       .getToString ();
    }

    /**
     * Create a {@link Param} with a constant boolean default value.
     *
     * @param sParamName
     *        Parameter name. May neither be <code>null</code> nor empty.
     * @param bDefault
     *        The constant boolean default value to be used.
     * @return The {@link Param} object and never <code>null</code>.
     */
    @NonNull
    public static Param createConstant (@NonNull @Nonempty final String sParamName, final boolean bDefault)
    {
      return createConstant (sParamName, boolean.class, Boolean.valueOf (bDefault));
    }

    /**
     * Create a {@link Param} with a constant default value.
     *
     * @param sParamName
     *        Parameter name. May neither be <code>null</code> nor empty.
     * @param aParamClass
     *        The parameter class. May not be <code>null</code>.
     * @param aDefault
     *        The constant default value to be used. May be <code>null</code>.
     * @return The {@link Param} object and never <code>null</code>.
     * @param <T>
     *        data type create the constant of
     */
    @NonNull
    public static <T> Param createConstant (@NonNull @Nonempty final String sParamName,
                                            @NonNull final Class <T> aParamClass,
                                            @Nullable final T aDefault)
    {
      return new Param (sParamName, aParamClass, () -> aDefault);
    }
  }

  @Immutable
  private static final class MockSupplier
  {
    private final Class <?> m_aDstClass;
    private final Param [] m_aParams;
    private final Function <IGetterDirectTrait [], ?> m_aFct;

    private MockSupplier (@NonNull final Class <?> aDstClass,
                          @Nullable final Param [] aParams,
                          @NonNull final Function <IGetterDirectTrait [], ?> aFct)
    {
      m_aDstClass = aDstClass;
      m_aParams = aParams;
      m_aFct = aFct;
    }

    /**
     * This method is responsible for invoking the provided factory/supplier/function with the
     * provided parameters.
     *
     * @param aProvidedParams
     *        The parameter array. May be <code>null</code> or empty.
     * @return The mocked value. May be <code>null</code> but that would be a relatively rare case.
     */
    @Nullable
    public Object getMockedValue (@Nullable final Object [] aProvidedParams)
    {
      IGetterDirectTrait [] aEffectiveParams = null;
      if (m_aParams != null && m_aParams.length > 0)
      {
        // Parameters are present - convert all to IConvertibleTrait
        final int nRequiredParams = m_aParams.length;
        final int nProvidedParams = ArrayHelper.getSize (aProvidedParams);

        aEffectiveParams = new IGetterDirectTrait [nRequiredParams];
        for (int i = 0; i < nRequiredParams; ++i)
        {
          if (i < nProvidedParams && aProvidedParams[i] != null)
          {
            // Param provided and not null -> use provided
            final Object aVal = aProvidedParams[i];
            aEffectiveParams[i] = () -> aVal;
          }
          else
          {
            // Not provided or null -> use default
            aEffectiveParams[i] = m_aParams[i].getDefaultValue ();
          }
        }
      }
      return m_aFct.apply (aEffectiveParams);
    }

    /**
     * Create a mock supplier for a constant value.
     *
     * @param aConstant
     *        The constant value to be returned. May not be <code>null</code>.
     * @return Never <code>null</code>.
     */
    @NonNull
    public static MockSupplier createConstant (@NonNull final Object aConstant)
    {
      ValueEnforcer.notNull (aConstant, "Constant");
      return new MockSupplier (aConstant.getClass (), null, aParam -> aConstant);
    }

    /**
     * Create a mock supplier for a factory without parameters.
     *
     * @param aDstClass
     *        The destination class to be mocked. May not be <code>null</code>.
     * @param aSupplier
     *        The supplier/factory without parameters to be used. May not be <code>null</code>.
     * @return Never <code>null</code>.
     * @param <T>
     *        The type to be mocked
     */
    @NonNull
    public static <T> MockSupplier createNoParams (@NonNull final Class <T> aDstClass,
                                                   @NonNull final Supplier <T> aSupplier)
    {
      ValueEnforcer.notNull (aDstClass, "DstClass");
      ValueEnforcer.notNull (aSupplier, "Supplier");
      return new MockSupplier (aDstClass, null, aParam -> aSupplier.get ());
    }

    /**
     * Create a mock supplier with parameters.
     *
     * @param aDstClass
     *        The destination class to be mocked. May not be <code>null</code>.
     * @param aParams
     *        The parameter declarations to be used. May not be <code>null</code>.
     * @param aSupplier
     *        The generic function to be invoked. Must take an array of {@link IGetterDirectTrait}
     *        and return an instance of the passed class.
     * @return Never <code>null</code>.
     * @param <T>
     *        The type to be mocked
     */
    @NonNull
    public static <T> MockSupplier create (@NonNull final Class <T> aDstClass,
                                           @NonNull final Param [] aParams,
                                           @NonNull final Function <IGetterDirectTrait [], T> aSupplier)
    {
      ValueEnforcer.notNull (aDstClass, "DstClass");
      ValueEnforcer.notNull (aParams, "Params");
      ValueEnforcer.notNull (aSupplier, "Supplier");
      return new MockSupplier (aDstClass, aParams, aSupplier);
    }
  }

  private static final ICommonsMap <Class <?>, MockSupplier> STATIC_SUPPLIERS = new CommonsWeakHashMap <> ();
  private final ICommonsMap <Class <?>, MockSupplier> m_aPerInstanceSupplier = new CommonsWeakHashMap <> ();

  static
  {
    // Create default mappings for primitive types
    STATIC_SUPPLIERS.put (boolean.class, MockSupplier.createConstant (CGlobal.DEFAULT_BOOLEAN_OBJ));
    STATIC_SUPPLIERS.put (Boolean.class, MockSupplier.createConstant (CGlobal.DEFAULT_BOOLEAN_OBJ));
    STATIC_SUPPLIERS.put (byte.class, MockSupplier.createConstant (CGlobal.DEFAULT_BYTE_OBJ));
    STATIC_SUPPLIERS.put (Byte.class, MockSupplier.createConstant (CGlobal.DEFAULT_BYTE_OBJ));
    STATIC_SUPPLIERS.put (char.class, MockSupplier.createConstant (CGlobal.DEFAULT_CHAR_OBJ));
    STATIC_SUPPLIERS.put (Character.class, MockSupplier.createConstant (CGlobal.DEFAULT_CHAR_OBJ));
    STATIC_SUPPLIERS.put (double.class, MockSupplier.createConstant (CGlobal.DEFAULT_DOUBLE_OBJ));
    STATIC_SUPPLIERS.put (Double.class, MockSupplier.createConstant (CGlobal.DEFAULT_DOUBLE_OBJ));
    STATIC_SUPPLIERS.put (float.class, MockSupplier.createConstant (CGlobal.DEFAULT_FLOAT_OBJ));
    STATIC_SUPPLIERS.put (Float.class, MockSupplier.createConstant (CGlobal.DEFAULT_FLOAT_OBJ));
    STATIC_SUPPLIERS.put (int.class, MockSupplier.createConstant (CGlobal.DEFAULT_INT_OBJ));
    STATIC_SUPPLIERS.put (Integer.class, MockSupplier.createConstant (CGlobal.DEFAULT_INT_OBJ));
    STATIC_SUPPLIERS.put (long.class, MockSupplier.createConstant (CGlobal.DEFAULT_LONG_OBJ));
    STATIC_SUPPLIERS.put (Long.class, MockSupplier.createConstant (CGlobal.DEFAULT_LONG_OBJ));
    STATIC_SUPPLIERS.put (short.class, MockSupplier.createConstant (CGlobal.DEFAULT_SHORT_OBJ));
    STATIC_SUPPLIERS.put (Short.class, MockSupplier.createConstant (CGlobal.DEFAULT_SHORT_OBJ));

    // Create some basic simple type mappings
    {
      final Supplier <String> aStringSupplier = new Supplier <> ()
      {
        private final AtomicInteger m_aCount = new AtomicInteger (0);

        /**
         * @return A unique string value in the form "strN". Never <code>null</code> nor empty.
         */
        @NonNull
        @Nonempty
        public String get ()
        {
          return "str" + m_aCount.incrementAndGet ();
        }
      };
      registerStatic (String.class, aStringSupplier);
    }
    registerStatic (LocalDate.class, PDTFactory::getCurrentLocalDate);
    registerStatic (OffsetDate.class, PDTFactory::getCurrentOffsetDate);
    registerStatic (XMLOffsetDate.class, PDTFactory::getCurrentXMLOffsetDate);

    registerStatic (LocalTime.class, PDTFactory::getCurrentLocalTime);
    registerStatic (OffsetTime.class, PDTFactory::getCurrentOffsetTime);
    registerStatic (XMLOffsetTime.class, PDTFactory::getCurrentXMLOffsetTime);

    registerStatic (LocalDateTime.class, PDTFactory::getCurrentLocalDateTime);
    registerStatic (OffsetDateTime.class, PDTFactory::getCurrentOffsetDateTime);
    registerStatic (XMLOffsetDateTime.class, PDTFactory::getCurrentXMLOffsetDateTime);

    registerStatic (ZonedDateTime.class, PDTFactory::getCurrentZonedDateTime);
    registerStaticConstant (BigDecimal.ZERO);
    registerStaticConstant (BigInteger.ZERO);
  }

  /**
   * Default constructor without any per-instance mock suppliers.
   */
  public CommonsMock ()
  {}

  /**
   * Check if a class can be registered.
   *
   * @param aClass
   *        The class to check
   * @return <code>true</code> for everything except {@link Object}.
   */
  private static boolean _canRegister (final Class <?> aClass)
  {
    return aClass != Object.class;
  }

  /**
   * Register a constant mock object. That class will always be mocked with the specified instance.
   *
   * @param aObject
   *        The object to be used as a mock result. May not be <code>null</code> .
   * @param <T>
   *        The type to be mocked
   */
  public static <T> void registerStaticConstant (@NonNull final T aObject)
  {
    registerStatic (MockSupplier.createConstant (aObject));
  }

  /**
   * Register a simple supplier (=factory) to be invoked when an instance of the passed class is to
   * be mocked. This method does not give you any possibility to provide parameters and so this
   * works only if mock instance creation is fixed.
   *
   * @param aClass
   *        The class to be mocked. May not be <code>null</code>.
   * @param aSupplier
   *        The supplier/factory to be invoked when to mock this class. May not be
   *        <code>null</code>.
   * @param <T>
   *        The type to be mocked
   */
  public static <T> void registerStatic (@NonNull final Class <T> aClass, @NonNull final Supplier <T> aSupplier)
  {
    registerStatic (MockSupplier.createNoParams (aClass, aSupplier));
  }

  /**
   * Create a mock supplier with parameters.
   *
   * @param aDstClass
   *        The destination class to be mocked. May not be <code>null</code>.
   * @param aParams
   *        The parameter declarations to be used. May not be <code>null</code>.
   * @param aSupplier
   *        The generic function to be invoked. Must take an array of {@link IGetterDirectTrait} and
   *        return an instance of the passed class.
   * @param <T>
   *        The type to be mocked
   */
  public static <T> void registerStatic (@NonNull final Class <T> aDstClass,
                                         @NonNull final Param [] aParams,
                                         @NonNull final Function <IGetterDirectTrait [], T> aSupplier)
  {
    registerStatic (MockSupplier.create (aDstClass, aParams, aSupplier));
  }

  /**
   * Register a mock supplier into the provided map.
   *
   * @param aSupplier
   *        Supplier to be registered. May not be <code>null</code>.
   * @param aTargetMap
   *        Map to register it to. May not be <code>null</code>.
   */
  private static void _register (@NonNull final MockSupplier aSupplier,
                                 @NonNull final Map <Class <?>, MockSupplier> aTargetMap)
  {
    ValueEnforcer.notNull (aSupplier, "Supplier");
    ValueEnforcer.notNull (aTargetMap, "TargetMap");

    final Class <?> aClass = aSupplier.m_aDstClass;
    if (aTargetMap.containsKey (aClass))
      throw new IllegalArgumentException ("A static for class " + aClass.getName () + " is already contained!");

    if (false)
    {
      // Register only the class
      aTargetMap.put (aClass, aSupplier);
    }
    else
    {
      // Register the whole class hierarchy list
      for (final Class <?> aRealClass : ClassHierarchyCache.getClassHierarchy (aClass))
        if (_canRegister (aRealClass))
          aTargetMap.computeIfAbsent (aRealClass, k -> aSupplier);
    }
  }

  /**
   * Register an arbitrary MockSupplier that is available across tests!
   *
   * @param aSupplier
   *        The supplier to be registered. May not be <code>null</code>.
   */
  public static void registerStatic (@NonNull final MockSupplier aSupplier)
  {
    // Register globally
    _register (aSupplier, STATIC_SUPPLIERS);
  }

  /**
   * Register a constant mock object. That class will always be mocked with the specified instance.
   *
   * @param aObject
   *        The object to be used as a mock result. May not be <code>null</code> .
   * @param <T>
   *        The type to be mocked
   */
  public <T> void registerPerInstanceConstant (@NonNull final T aObject)
  {
    registerPerInstance (MockSupplier.createConstant (aObject));
  }

  /**
   * Register a simple supplier (=factory) to be invoked when an instance of the passed class is to
   * be mocked. This method does not give you any possibility to provide parameters and so this
   * works only if mock instance creation is fixed.
   *
   * @param aClass
   *        The class to be mocked. May not be <code>null</code>.
   * @param aSupplier
   *        The supplier/factory to be invoked when to mock this class. May not be
   *        <code>null</code>.
   * @param <T>
   *        The type to be mocked
   */
  public <T> void registerPerInstance (@NonNull final Class <T> aClass, @NonNull final Supplier <T> aSupplier)
  {
    registerPerInstance (MockSupplier.createNoParams (aClass, aSupplier));
  }

  /**
   * Create a mock supplier with parameters.
   *
   * @param aDstClass
   *        The destination class to be mocked. May not be <code>null</code>.
   * @param aParams
   *        The parameter declarations to be used. May not be <code>null</code>.
   * @param aSupplier
   *        The generic function to be invoked. Must take an array of {@link IGetterDirectTrait} and
   *        return an instance of the passed class.
   * @param <T>
   *        The type to be mocked
   */
  public <T> void registerPerInstance (@NonNull final Class <T> aDstClass,
                                       @NonNull final Param [] aParams,
                                       @NonNull final Function <IGetterDirectTrait [], T> aSupplier)
  {
    registerPerInstance (MockSupplier.create (aDstClass, aParams, aSupplier));
  }

  /**
   * Register an arbitrary MockSupplier.
   *
   * @param aSupplier
   *        The supplier to be registered. May not be <code>null</code>.
   */
  public void registerPerInstance (@NonNull final MockSupplier aSupplier)
  {
    // Register per-instance
    _register (aSupplier, m_aPerInstanceSupplier);
  }

  @NonNull
  private Object _mock (@NonNull final Class <?> aClass,
                        @Nullable final Object [] aParams,
                        final int nLevel) throws Exception
  {
    // Check for static supplier
    final MockSupplier aStatic = STATIC_SUPPLIERS.get (aClass);
    if (aStatic != null)
      return aStatic.getMockedValue (aParams);

    // Check for per-instance supplier
    final MockSupplier aInstance = m_aPerInstanceSupplier.get (aClass);
    if (aInstance != null)
      return aInstance.getMockedValue (aParams);

    // Is it an array?
    if (aClass.isArray ())
    {
      final Class <?> aArrayType = aClass.getComponentType ();

      if (aArrayType == boolean.class)
        return ArrayHelper.createBooleanArray ();
      if (aArrayType == byte.class)
        return ArrayHelper.createByteArray ();
      if (aArrayType == char.class)
        return ArrayHelper.createCharArray ();
      if (aArrayType == double.class)
        return ArrayHelper.createDoubleArray ();
      if (aArrayType == float.class)
        return ArrayHelper.createFloatArray ();
      if (aArrayType == int.class)
        return ArrayHelper.createIntArray ();
      if (aArrayType == long.class)
        return ArrayHelper.createLongArray ();
      if (aArrayType == short.class)
        return ArrayHelper.createShortArray ();

      final Object [] ret = ArrayHelper.createArray (aArrayType, 1);
      ret[0] = _mock (aArrayType, null, nLevel + 1);
      return ret;
    }

    // As enums have no constructors use the first enum constant
    if (aClass.isEnum ())
    {
      return aClass.getEnumConstants ()[0];
    }

    // Find constructor
    for (final Constructor <?> c : aClass.getConstructors ())
    {
      try
      {
        // c.setAccessible (true);
        final Object [] aCtorParams = new Object [c.getParameterCount ()];
        int nParam = 0;
        for (final Class <?> aParamClass : c.getParameterTypes ())
        {
          // Avoid infinite recursion
          if (EqualsHelper.identityEqual (aParamClass, aClass))
            aCtorParams[nParam++] = null;
          else
            aCtorParams[nParam++] = _mock (aParamClass, null, nLevel + 1);
        }
        return c.newInstance (aCtorParams);
      }
      catch (final Exception ex)
      {
        // continue to exception below
      }
    }

    // Ooops
    throw new IllegalStateException ("Class " + aClass.getName () + " has no mockable constructor!");
  }

  /**
   * Create a mock instance of the passed class.
   *
   * @param aClass
   *        The class to be mocked. May not be <code>null</code>.
   * @param aParams
   *        An optional array of parameters to be passed to the mocking supplier. May be
   *        <code>null</code> or empty.
   * @return The mocked object. Never <code>null</code>.
   * @throws IllegalStateException
   *         If an exception occurred during the mock instance creation.
   * @param <T>
   *        The type to be mocked
   */
  @NonNull
  public <T> T mock (@NonNull final Class <T> aClass, @Nullable final Object... aParams)
  {
    try
    {
      // Try to dynamically create the respective object
      final T ret = GenericReflection.uncheckedCast (_mock (aClass, aParams, 0));

      // Register for future use :)
      if (!m_aPerInstanceSupplier.containsKey (aClass))
        registerPerInstanceConstant (ret);
      return ret;
    }
    catch (final Exception ex)
    {
      throw new IllegalStateException ("Failed to mock class " + aClass.getName (), ex);
    }
  }

  /**
   * Create a {@link List} of mocked objects.
   *
   * @param nCount
   *        Number of objects to be mocked. Must be &ge; 0.
   * @param aClass
   *        The class to be mocked.
   * @param aParams
   *        An optional array of parameters to be passed to the mocking supplier for each object to
   *        be mocked. May be <code>null</code> or empty.
   * @return The list with <code>nCount</code> entries.
   * @param <T>
   *        The type to be mocked
   */
  @NonNull
  @ReturnsMutableCopy
  public <T> ICommonsList <T> mockMany (@Nonnegative final int nCount,
                                        @NonNull final Class <T> aClass,
                                        @Nullable final Object... aParams)
  {
    final ICommonsList <T> ret = new CommonsArrayList <> (nCount);
    for (int i = 0; i < nCount; ++i)
      ret.add (mock (aClass, aParams));
    return ret;
  }

  /**
   * Create a {@link ICommonsSet} of mocked objects.
   *
   * @param nCount
   *        Number of objects to be mocked. Must be &ge; 0.
   * @param aClass
   *        The class to be mocked.
   * @param aParams
   *        An optional array of parameters to be passed to the mocking supplier for each object to
   *        be mocked. May be <code>null</code> or empty.
   * @return The set with <code>nCount</code> entries.
   * @param <T>
   *        The type to be mocked
   */
  @NonNull
  @ReturnsMutableCopy
  public <T> ICommonsSet <T> mockSet (@Nonnegative final int nCount,
                                      @NonNull final Class <T> aClass,
                                      @Nullable final Object... aParams)
  {
    final ICommonsSet <T> ret = new CommonsHashSet <> (nCount);
    for (int i = 0; i < nCount; ++i)
      ret.add (mock (aClass, aParams));
    return ret;
  }
}
