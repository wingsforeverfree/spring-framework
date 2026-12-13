/*
 * Copyright 2002-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.beans.factory.config;

import org.springframework.beans.BeansException;

/**
 * 工厂后置处理器：在普通业务 Bean 创建之前，提供修改 BeanDefinition 和工厂配置的机会。
 * 可以把 BeanDefinition 理解为“创建 Bean 的说明书”，这个接口主要用来调整说明书，
 * 例如把某个 Bean 改成懒加载、修改属性值，或处理配置中的属性占位符。
 *
 * 执行时机：ApplicationContext 在 refresh() 的 invokeBeanFactoryPostProcessors()
 * 阶段获取并执行这类处理器。处理器本身需要先成为实例，普通业务 Bean 则留到后面创建。
 * 如果处理器是以 BeanDefinition 注册的，容器会通过 getBean() 获取或创建它；
 * 也可以通过 ApplicationContext 的 addBeanFactoryPostProcessor() 直接添加处理器实例。
 *
 * 与另外两个接口的区别：
 * 1. BeanDefinitionRegistryPostProcessor 是本接口的子接口，增加了一个更早的回调，
 *    方便先补充新的 BeanDefinition，然后再执行 postProcessBeanFactory()。
 * 2. BeanPostProcessor 面向创建过程中的 Bean 对象，例如参与依赖注入、初始化和代理创建。
 *    当前接口则面向 BeanDefinition 和工厂配置，不应该在这里调用 getBean() 提前获取普通业务 Bean，
 *    否则这些对象可能错过后续尚未注册的 BeanPostProcessor。
 *
 * 结合当前学习链路：ConfigurationClassPostProcessor 实现了子接口，先解析 Config、NameConfig，
 * 注册其中 @Bean 方法对应的定义，再执行继承自本接口的工厂回调，处理配置类增强等事情。
 *
 * 执行顺序：自动发现的处理器在各自处理阶段按 PriorityOrdered、Ordered、其他处理器分组执行；
 * 编程式添加的实例按注册顺序处理，不按这两个接口排序。@Order 注解不用于这里的排序。
 *
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @since 06.07.2003
 * @see BeanPostProcessor
 * @see PropertyResourceConfigurer
 */
@FunctionalInterface
public interface BeanFactoryPostProcessor {

	/**
	 * 在普通业务 Bean 创建之前，调整 Bean 的定义或工厂配置。
	 * 例如通过 beanFactory.getBeanDefinition(beanName) 取得定义，再修改其属性值或懒加载标记。
	 * 这里操作的是创建规则，不是直接修改已经创建的业务对象；返回：无。
	 * @param beanFactory 当前容器的 BeanFactory，可以查询和修改 BeanDefinition，也可以配置工厂
	 * @throws BeansException 处理定义或工厂配置失败时抛出
	 */
	void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException;

}
