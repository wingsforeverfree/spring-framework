/*
 * Copyright 2002-2010 the original author or authors.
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

package org.springframework.beans.factory.support;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;

/**
 * Extension to the standard {@link BeanFactoryPostProcessor} SPI, allowing for
 * the registration of further bean definitions <i>before</i> regular
 * BeanFactoryPostProcessor detection kicks in. In particular,
 * BeanDefinitionRegistryPostProcessor may register further bean definitions
 * which in turn define BeanFactoryPostProcessor instances.
 *
 * 学习笔记：这个接口让我们能在普通业务 Bean 创建之前，向容器中补充 BeanDefinition。
 * 可以把 BeanDefinition 理解为“创建 Bean 的说明书”，注册说明书不等于创建对象。
 *
 * 它继承了 BeanFactoryPostProcessor，因此实现类需要提供两个方法：
 * 1. postProcessBeanDefinitionRegistry()：先执行，可以查询、增加、修改或删除 Bean 的定义。
 * 2. postProcessBeanFactory()：后执行，通常用来调整已有定义和 BeanFactory 的配置。
 *
 * 为什么要先执行第一个方法？因为新注册的定义中也可能包含后置处理器，
 * Spring 需要继续找到这些处理器，让它们也有机会参与后面的处理。
 *
 * 例如 ConfigurationClassPostProcessor 的执行过程：
 * 容器构造时注册它的定义 → refresh() 中通过 getBean() 创建它的实例 → 调用第一个方法，
 * 解析 Config、NameConfig 中的 @Bean 方法，将 testBean、name 等定义注册到容器。
 * 之后再调用第二个方法，处理配置类增强等事情。
 *
 * 注意：执行这些方法时，处理器自己已经是对象，但不应该在这里提前创建普通业务 Bean。
 * 它与 BeanPostProcessor 不同：这里处理定义和工厂配置，后者参与 Bean 对象的创建和初始化。
 *
 * @author Juergen Hoeller
 * @since 3.0.1
 * @see org.springframework.context.annotation.ConfigurationClassPostProcessor
 */
public interface BeanDefinitionRegistryPostProcessor extends BeanFactoryPostProcessor {

	/**
	 * Modify the application context's internal bean definition registry after its
	 * standard initialization. All regular bean definitions will have been loaded,
	 * but no beans will have been instantiated yet. This allows for adding further
	 * bean definitions before the next post-processing phase kicks in.
	 *
	 * 学习笔记：Spring 获取到处理器实例后，调用这个方法，让它补充或调整 BeanDefinition。
	 * 例如把配置类中 @Bean 方法的信息注册成定义；此时只是登记创建规则，不执行该方法创建 Bean。
	 * 返回：无。
	 * @param registry 定义注册器，可以查询已有定义，也可以调用 registerBeanDefinition() 添加定义；
	 * 在当前学习的注解容器启动链路中，它是 DefaultListableBeanFactory
	 * @throws BeansException 处理或注册定义失败时抛出
	 */
	void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException;

}
